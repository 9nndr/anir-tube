#!/bin/bash
# Drives the real AnirTube UI on an Android 11 emulator and records IME (keyboard) state
# after every step. Read-only: nothing is written to the app except normal UI use.
set +e
export PATH="$ANDROID_SDK_ROOT/platform-tools:$PATH"

step() { echo; echo "########## $* ##########"; }
state() {
  local tag="$1"
  echo "----- IME STATE: $tag -----"
  adb shell dumpsys input_method > "ime-$tag.txt"
  grep -E "mInputShown|mShowRequested|mCurFocusedWindow|mServedView|mCurMethodId" "ime-$tag.txt" | head -6
  adb shell dumpsys window 2>/dev/null | grep -E "mCurrentFocus|mFocusedApp" | head -2
}
shot() { adb exec-out screencap -p > "$1.png"; echo "screenshot $1.png"; }
tap() { python3 ci/tap.py tap "$@"; }
dumpui() { python3 ci/tap.py dump | head -"${1:-40}"; }
wait_focus() {
  local want="$1" tries="${2:-30}" f=""
  for _ in $(seq 1 "$tries"); do
    f=$(adb shell dumpsys window | grep -m1 mCurrentFocus)
    echo "$f" | grep -q "$want" && { echo "focus ok: $f"; return 0; }
    sleep 2
  done
  echo "FOCUS TIMEOUT for $want; last=$f"
  return 1
}

step "settle after boot"
sleep 35
adb shell pm disable-user --user 0 com.google.android.setupwizard >/dev/null 2>&1
adb shell input keyevent 3
adb install -r apk/app-release.apk
adb shell dumpsys package y.y | grep -E "versionName|versionCode|userId" | head -3
adb shell settings put secure show_ime_with_hard_keyboard 1
adb logcat -c
adb logcat -v time > logcat-full.txt 2>&1 &
LOGPID=$!

step "cold start"
adb shell am start -W -n y.y/com.streamtube.app.MainActivity
wait_focus y.y 45
sleep 8
shot 01-home
state 01-home
dumpui 30

step "open the search screen (a real text field: keyboard expected)"
tap "بحث"
sleep 4
shot 02-search
state 02-search-open
dumpui 25
adb shell input text "quran"
sleep 3
state 03-search-typed
adb shell input keyevent 66
sleep 10
shot 03-results
state 04-results
dumpui 30

step "tap a search result while results are showing"
adb shell input tap 160 260
sleep 10
shot 04-player-from-result
state 05-player-from-result
wait_focus y.y 10
dumpui 40

step "player settings: speed page (after a search result)"
tap "الإعدادات"
sleep 4
shot 05-settings
state 06-settings
dumpui 40
tap "سرعة التشغيل"
sleep 4
shot 06-speed
state 07-speed
dumpui 40
tap "عادي"
sleep 4
shot 07-after-speed
state 08-after-speed

step "open and close the settings sheet twice more"
for i in 1 2; do
  tap "الإعدادات"; sleep 3; state "09-settings-$i"
  tap "سرعة التشغيل"; sleep 3; state "10-speed-$i"
  tap "عادي"; sleep 3; shot "08-closed-$i"; state "11-closed-$i"
done

step "leave the player, open a video from a link with no search field involved"
adb shell input keyevent 4
sleep 3
adb shell am force-stop y.y
sleep 2
adb shell am start -n y.y/com.streamtube.app.MainActivity -a android.intent.action.VIEW -d "https://www.youtube.com/watch?v=aqz-KE-bpKQ"
wait_focus y.y 45
sleep 12
shot 09-player-direct
state 12-player-direct
dumpui 50
tap "الإعدادات"
sleep 4
state 13-settings-direct
tap "سرعة التشغيل"
sleep 3
state 14-speed-direct
tap "عادي"
sleep 4
shot 10-after-speed-direct
state 15-after-speed-direct

step "focus the comment box (a real text field) then open the player settings"
adb shell uiautomator dump /sdcard/ui.xml
adb exec-out cat /sdcard/ui.xml > ui-comments.xml
dumpui 80
python3 ci/tap.py tap "أضف تعليقاً" || true
sleep 4
state 18-comment-focused
shot 12-comment-focused
tap "الإعدادات" || true
sleep 4
state 19-settings-after-comment
tap "سرعة التشغيل" || true
sleep 3
state 20-speed-after-comment
tap "عادي" || true
sleep 4
shot 13-after-speed-after-comment
state 21-after-speed-after-comment

step "tap the video surface"
adb shell input tap 160 200
sleep 3; shot 11-surface-tap; state 16-surface-tap
adb shell input tap 160 200
sleep 3; state 17-surface-tap2

step "ime requests in logcat"
adb shell uiautomator dump /sdcard/ui.xml
adb exec-out cat /sdcard/ui.xml > ui-final.xml
kill "$LOGPID" 2>/dev/null
sleep 1
grep -iE "InputMethodManager|ImeTracker|showSoftInput|hideSoftInput|startInput" logcat-full.txt | tail -150

step "done"
