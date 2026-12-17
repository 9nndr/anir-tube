#!/bin/bash
# Verification run 5 for 1.1.3-anir: a real text dialog (new playlist name), the settings search
# field, dismissing the keyboard and typing again, and focusing a field then going straight to
# the player's speed page. Records IME visibility and which node holds focus at each step.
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
adb shell dumpsys package y.y | grep -E "versionName|versionCode" | head -2
adb logcat -c
adb logcat -v time > logcat-full.txt 2>&1 &
LOGPID=$!
adb shell am start -W -n y.y/com.streamtube.app.MainActivity
wait_focus y.y 45
sleep 10
state 01-home

step "flow 2: a real text dialog, new playlist name"
tap "أنت"
sleep 4
shot 01-library
python3 ci/tap.py scroll "جديد" 5 || true
sleep 3
shot 02-library-scrolled
state 02-library
tap "جديد" || true
sleep 3
shot 03-name-dialog
state 03-name-dialog
tap "الاسم" || true
sleep 3
shot 04-dialog-field
state 04-dialog-field-focused
adb shell input text "test"
sleep 3
state 05-dialog-typed
shot 05-dialog-typed
adb shell input keyevent 4
sleep 3
state 06-dialog-dismissed

step "flow 3: the settings search field, dismiss and type again"
tap "الإعدادات"
sleep 4
shot 06-settings
state 07-settings
adb shell input tap 160 120
sleep 3
shot 07-settings-field
state 08-settings-field-focused
adb shell input text "1080"
sleep 3
state 09-settings-typed
shot 08-settings-typed
adb shell input keyevent 4
sleep 3
state 10-after-back
adb shell input tap 160 120
sleep 3
state 11-field-again
adb shell input text "60"
sleep 3
state 12-typed-again
shot 09-typed-again

step "with that field focused, go straight to the player and its speed page"
adb shell am start -n y.y/com.streamtube.app.MainActivity -a android.intent.action.VIEW -d "https://www.youtube.com/watch?v=aqz-KE-bpKQ"
wait_focus y.y 45
sleep 12
shot 10-player-after-field
state 13-player-after-field
tap "الإعدادات"
sleep 4
state 14-settings-sheet
tap "سرعة التشغيل"
sleep 3
shot 11-speed
state 15-speed
tap "عادي"
sleep 4
shot 12-after-speed
state 16-after-speed
adb shell input tap 160 200
sleep 3
state 17-surface-tap

step "logcat ime lines"
kill "$LOGPID" 2>/dev/null
sleep 1
grep -iE "InputMethodManager|ImeTracker|showSoftInput|hideSoftInput|startInput" logcat-full.txt | tail -60
step done
