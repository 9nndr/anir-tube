#!/bin/bash
# Decisive run: leave a text field focused with the keyboard hidden (search screen, then back),
# then open a video and drive the player's speed page. Does the keyboard come back?
set +e
export PATH="$ANDROID_SDK_ROOT/platform-tools:$PATH"
step() { echo; echo "########## $* ##########"; }
state() {
  echo "----- IME STATE: $1 -----"
  adb shell dumpsys input_method > "ime-$1.txt"
  grep -E "mInputShown|mShowRequested" "ime-$1.txt" | head -3
  adb shell dumpsys window 2>/dev/null | grep -m1 mCurrentFocus
  python3 ci/tap.py focus
}
shot() { adb exec-out screencap -p > "$1.png"; echo "screenshot $1.png"; }
tap() { python3 ci/tap.py tap "$@"; }
wait_focus() {
  for _ in $(seq 1 "${2:-40}"); do
    f=$(adb shell dumpsys window | grep -m1 mCurrentFocus)
    echo "$f" | grep -q "$1" && { echo "focus ok: $f"; return 0; }
    sleep 2
  done
  echo "FOCUS TIMEOUT $1: $f"; return 1
}

step "settle"
sleep 30
adb install -r apk/app-release.apk
adb logcat -c
adb logcat -v time > logcat-full.txt 2>&1 &
LOGPID=$!
adb shell am start -W -n y.y/com.streamtube.app.MainActivity
wait_focus y.y 45
sleep 10
state 01-home

step "search screen: focus the field, type, then go back"
tap "بحث"
sleep 4
state 02-search-focused
adb shell input text "quran"
sleep 3
state 03-typed
adb shell input keyevent 4
sleep 4
shot 01-after-back
state 04-after-back

step "open a video from a link with a text field still focused"
adb shell am start -n y.y/com.streamtube.app.MainActivity -a android.intent.action.VIEW -d "https://www.youtube.com/watch?v=aqz-KE-bpKQ"
wait_focus y.y 45
sleep 12
shot 02-player
state 05-player

step "settings -> speed -> pick a speed"
tap "الإعدادات"
sleep 4
shot 03-settings
state 06-settings
tap "سرعة التشغيل"
sleep 3
shot 04-speed
state 07-speed
tap "عادي"
sleep 5
shot 05-after-speed
state 08-after-speed

step "open and close settings again"
tap "الإعدادات"
sleep 3
state 09-settings-2
tap "سرعة التشغيل"
sleep 3
tap "عادي"
sleep 5
shot 06-after-speed-2
state 10-after-speed-2

step "quality page too"
tap "الإعدادات"
sleep 3
tap "الجودة" || true
sleep 3
state 11-quality
adb shell input keyevent 4
sleep 3
shot 07-quality-back
state 12-quality-back

step "logcat ime lines"
kill "$LOGPID" 2>/dev/null
sleep 1
grep -iE "InputMethodManager|ImeTracker|showSoftInput|hideSoftInput|startInput" logcat-full.txt | tail -80
step done
