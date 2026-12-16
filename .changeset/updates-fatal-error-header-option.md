---
'expo-updates': patch
'@expo/config-plugins': patch
'@expo/config-types': patch
---

Add the `updates.enableFatalErrorHeader` option. Set it to `false` to stop `expo-updates` from sending the `Expo-Fatal-Error` request header and from writing the text of a launch error to the `expo-error.log` file on the device. The default is `true`, so the behavior of current apps does not change.
