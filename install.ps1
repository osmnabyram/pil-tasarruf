$adb="$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb install -r "$PSScriptRoot\app\build\outputs\apk\debug\app-debug.apk"
& $adb shell pm grant com.pilapk android.permission.WRITE_SECURE_SETTINGS
& $adb shell appops set com.pilapk WRITE_SETTINGS allow
& $adb shell monkey -p com.pilapk 1
