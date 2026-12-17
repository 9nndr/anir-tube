#!/bin/bash
# Verification run for 1.1.3-anir: a second real text-field flow (settings search), a text
# dialog, dismissing the keyboard and typing again, and focusing a field then going straight
# to the player's speed page. Records IME visibility and which node holds focus at each step.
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

step "flow 2: the settings search field"
tap "الإعدادات"
sleep 5
shot 01-settings-screen
state 02-settings-screen
tap "بحث في الإعدادات"
sleep 3
shot 02-settings-field
state 03-settings-field-focused
adb shell input text "1080"
sleep 3
state 04-settings-typed
shot 03-settings-typed

step "dismiss the keyboard the normal way, then type again"
adb shell input keyevent 4
sleep 3
state 05-after-back
shot 04-after-back
tap "بحث في الإعدادات"
sleep 3
state 06-field-again
adb shell input text "60"
sleep 3
state 07-typed-again
shot 05-typed-again

step "with the field focused and the keyboard up, go straight to the player"
adb shell am start -n y.y/com.streamtube.app.MainActivity -a android.intent.action.VIEW -d "https://www.youtube.com/watch?v=aqz-KE-bpKQ"
wait_focus y.y 45
sleep 12
shot 06-player-after-field
state 08-player-after-field
tap "الإعدادات"
sleep 4
state 09-settings-sheet
tap "سرعة التشغيل"
sleep 3
shot 07-speed
state 10-speed
tap "عادي"
sleep 4
shot 08-after-speed
state 11-after-speed

step "flow 3: a real text dialog (new playlist name)"
python3 ci/tap.py scroll "حفظ" 6 || true
sleep 3
shot 09-save-sheet
state 12-save-sheet
tap "قائمة تشغيل جديدة" || true
sleep 3
shot 10-name-dialog
state 13-name-dialog
tap "الاسم" || true
sleep 3
state 14-dialog-field-focused
adb shell input text "test"
sleep 3
state 15-dialog-typed
shot 11-dialog-typed
adb shell input keyevent 4
sleep 3
state 16-dialog-dismissed

step "and straight from that dialog to the player settings"
adb shell input tap 160 120
sleep 2
tap "الإعدادات" || true
sleep 3
tap "سرعة التشغيل" || true
sleep 3
shot 12-speed-after-dialog
state 17-speed-after-dialog

step "logcat ime lines"
kill "$LOGPID" 2>/dev/null
sleep 1
grep -iE "InputMethodManager|ImeTracker|showSoftInput|hideSoftInput|startInput" logcat-full.txt | tail -60
step done
