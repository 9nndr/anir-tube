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
  grep -E "mInputShown|mShowRequested|mCurFocusedWindow|mServedView|mCurMethodId|mServedInputConnection" "ime-$tag.txt" | head -10
  adb shell dumpsys window 2>/dev/null | grep -E "mCurrentFocus|mFocusedApp" | head -2
}
shot() { adb exec-out screencap -p > "$1.png"; echo "screenshot $1.png"; }
tap() { python3 ci/tap.py tap "$@"; }
dumpui() { python3 ci/tap.py dump | head -"${1:-40}"; }

step "install"
adb install -r apk/app-release.apk
adb shell dumpsys package y.y | grep -E "versionName|versionCode" | head -3
adb shell settings put secure show_ime_with_hard_keyboard 1
adb logcat -c
adb logcat -v time > logcat-full.txt 2>&1 &
LOGPID=$!

step "cold start"
adb shell am start -W -n y.y/.MainActivity
sleep 20
shot 01-home
state 01-home
dumpui 30

step "open the search screen (a real text field: keyboard expected)"
tap "بحث"
sleep 4
shot 02-search
state 02-search-open
adb shell input text "quran"
sleep 3
state 03-search-typed
adb shell input keyevent 66
sleep 10
shot 03-results
state 04-results
dumpui 30

step "leave search with back"
adb shell input keyevent 4
sleep 4
shot 04-home-back
state 05-home-back

step "open a video from a link (no search field involved)"
adb shell am start -a android.intent.action.VIEW -d "https://www.youtube.com/watch?v=aqz-KE-bpKQ"
sleep 16
shot 05-player
state 06-player
dumpui 60

step "player settings: speed page"
tap "الإعدادات"
sleep 4
shot 06-settings
state 07-settings
dumpui 40
tap "سرعة التشغيل"
sleep 4
shot 07-speed
state 08-speed
dumpui 40
tap "عادي"
sleep 4
shot 08-after-speed
state 09-after-speed

step "open and close the settings sheet twice more"
for i in 1 2; do
  tap "الإعدادات"; sleep 3; state "10-settings-$i"
  tap "سرعة التشغيل"; sleep 3; state "11-speed-$i"
  tap "عادي"; sleep 3; shot "09-closed-$i"; state "12-closed-$i"
done

step "tap the video surface and the play control"
adb shell input tap 160 300
sleep 3; shot 10-player-tap; state 13-player-tap
adb shell input tap 160 640
sleep 3; state 14-bottom-tap

step "search result -> player -> settings"
adb shell input keyevent 4
sleep 3
tap "بحث"
sleep 4
adb shell input text "quran"
sleep 3
adb shell input keyevent 66
sleep 10
state 15-search-again
dumpui 30
tap "quran" 1
sleep 12
shot 11-player-from-search
state 16-player-from-search
dumpui 40
tap "الإعدادات"
sleep 4
state 17-settings-from-search
tap "سرعة التشغيل"
sleep 3
state 18-speed-from-search
tap "عادي"
sleep 4
shot 12-after-speed-from-search
state 19-after-speed-from-search

step "watch details: comments composer"
adb shell uiautomator dump /sdcard/ui.xml
adb exec-out cat /sdcard/ui.xml > ui-final.xml
dumpui 80

step "ime requests in logcat"
kill "$LOGPID" 2>/dev/null
sleep 1
grep -iE "InputMethodManager|ImeTracker|showSoftInput|hideSoftInput|startInput" logcat-full.txt | tail -150

step "done"
