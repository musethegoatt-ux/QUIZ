# QuizPilot Android starter

This is an Android Studio project for a built-in browser plus an AI question/explanation panel. It can open Google Forms, accept pasted question text, request an explanation from your own backend, and copy the response.

## Important limitation
This environment does not have the Android SDK or Gradle installed, so I cannot compile or verify an APK here. Open this project in Android Studio to build the installable APK.

## Build the APK
1. Install Android Studio on a computer.
2. Open this folder (`QuizPilotAndroid`) as an existing project.
3. Allow Gradle sync and install the Android SDK Platform 35 if prompted.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. Android Studio will show the generated APK location (usually `app/build/outputs/apk/debug/app-debug.apk`).

## Set up the AI backend
The API key you shared earlier should be treated as compromised. Revoke it and create a replacement. Do not put the key in the Android app or send it in chat.

1. Deploy the `backend` folder to a Node.js hosting provider that supports HTTPS.
2. Set the server environment variable `OPENAI_API_KEY` to your replacement key in the provider's secret/environment-variable settings.
3. Optional: set `OPENAI_MODEL` to a model available to your API project.
4. Start the server with `npm install` then `npm start`.
5. Confirm `https://YOUR-SERVER/health` returns `{"ok":true}`.
6. In QuizPilot, paste `https://YOUR-SERVER` into the Backend URL field.

## Current scope
- Built-in WebView browser with address, back, and forward controls.
- Manual question-and-choice input for the AI helper.
- AI explanation / suggested answer display.
- Copy response to clipboard.

The app does not silently read every Google Form question or auto-submit answers. Browser pages can restrict access to their contents, and a robust accessibility-based form assistant would need additional permissions and careful testing.

## Build online with GitHub Actions (no Android Studio needed)
1. Sign in to GitHub and create a **new empty repository** named `QuizPilot`.
2. Extract the ZIP on your computer. In the repository page, choose **Add file > Upload files** and upload the contents of the `QuizPilotAndroid` folder (including the hidden `.github` folder and its workflow file). Commit the upload to the `main` branch.
3. Open the repository's **Actions** tab. Select **Build QuizPilot APK** and click **Run workflow** if it has not started automatically.
4. Wait for the workflow to finish successfully. Open the completed run and download **QuizPilot-debug-apk** under **Artifacts**.
5. Extract the artifact ZIP. It contains `app-debug.apk`, which you can transfer to your Android phone and install.

The workflow builds a debug APK for testing. It is not a Play Store release build. The AI helper also requires a separately deployed backend; never place your OpenAI API key in the app or repository.
