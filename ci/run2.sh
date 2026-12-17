#!/bin/bash
# Decisive run: does a text field that keeps focus make the keyboard return on the player's
# speed page? Read-only UI driving; nothing is written to the app.
set +e
export PATH="$ANDROID_SDK_ROOT/platform-tools:$PATH"
step() { echo; echo "########## $* ##########"; }
state() {
  echo "----- IME STATE: $1 -----"
  adb shell dumpsys input_method > "ime-$1.txt"
  grep -E "mInputShown|mShowRequested|mCurFocusedWindow" "ime-$1.txt" | head -4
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
adb shell am start -n y.y/com.streamtube.app.MainActivity -a android.intent.action.VIEW -d "https://www.youtube.com/watch?v=aqz-KE-bpKQ"
wait_focus y.y 45
sleep 12
shot 01-watch
state 01-watch

step "scroll the details page to the comment box and tap it"
python3 ci/tap.py scroll "أضف تعليقاً" 6 || true
sleep 4
shot 02-comment-tapped
state 02-comment-tapped

step "open the player controls, then settings, then the speed page"
adb shell input tap 160 120
sleep 2
tap "الإعدادات" || true
sleep 4
shot 03-settings
state 03-settings
tap "سرعة التشغيل" || true
sleep 3
state 04-speed
tap "عادي" || true
sleep 4
shot 04-after-speed
state 05-after-speed

step "repeat once"
adb shell input tap 160 120
sleep 2
tap "الإعدادات" || true
sleep 3
tap "سرعة التشغيل" || true
sleep 3
tap "عادي" || true
sleep 4
shot 05-after-speed-2
state 06-after-speed-2

step "the history screen's search field"
adb shell am force-stop y.y
sleep 2
adb shell am start -n y.y/com.streamtube.app.MainActivity
wait_focus y.y 45
sleep 10
tap "أنت" || true
sleep 4
tap "سجلّ المشاهدة" || true
sleep 5
shot 06-history
state 07-history
tap "بحث" || true
sleep 3
state 08-history-search-open
adb shell input text "quran"
sleep 3
state 09-history-typed
python3 ci/tap.py dump | head -40
adb shell input keyevent 4
sleep 2
state 10-history-back

step "logcat ime lines"
kill "$LOGPID" 2>/dev/null
sleep 1
grep -iE "InputMethodManager|ImeTracker|showSoftInput|hideSoftInput|startInput" logcat-full.txt | tail -120
step done
