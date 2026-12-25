<h1 align="center">Session Library</h1>
<p align="center">Version: <b>v1.0.0</b></p>

## Installation Guide

**Step 1 : Add config details**<br>

Add the JitPack repository to your project-level build file also define the authToken in gradle.properties.
If using the old version of Studio then it will be added in the build.gradle file else it will be added in settings.gradle file. 
```
allprojects {
    repositories {
	...
	 maven {
            url "https://jitpack.io"
            credentials { username authToken }
        }
}
```
<br><br>
**Step 2 : Add the dependency**
```
dependencies {
    implementation 'com.github.Teodor-N-Dimitrov:session-lib:release_version'
}
```
<br><br>
**Step 3 : Add the token to $HOME/.gradle/gradle.properties**<br>

```authToken=jp_92q66gugsrnfh4mh3ac3iboc22```
<br><br>
**Step 4 : Lib initialization**<br>

Create a manager class as a **SessionLibInitializer** and call the method **SessionLibInitializer.initialize()** in `onCreate()` method of your application class. This ensures that the library is bound to your application, initialized only once, and remains active throughout the lifecycle of your app, as it internally uses the application's lifecycle rather than the activity's.

```
object SessionLibInitializer {

    private var wasInitialized: Boolean = false

    fun initialize(onSetupCompleted: (() -> Unit)? = null, onSetupFailure: (() -> Unit)? = null) {
        val langCode = LocaleHelper.getLanguage().locale
        val langName = LocaleHelper.getLanguage().name
        SessionLibManager.initializeSessionLib(
            lifecycleOwner = ProcessLifecycleOwner.get(),
            application = Controller.instance,
            applicationId = BuildConfig.APPLICATION_ID,
            versionName = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE.toString(),
            appName = Controller.instance.getString(R.string.app_name),
            appPrefix = "yourAppPrefixHere",
            languageCode = langCode,
            languageName = langName,
            needToEnableLogs = BuildConfig.DEBUG,
            shouldShowAdsBeforeSession = true,
            isAppSingleActivityArchitecture = true,
            shouldInitDefaultMonetization = true,
            shouldShowDoubleRevenueFeature = true,
            nextSyncTime = 30,
            isAppInXPMode = true,
            appRestartDuration = 60L,
            onSuccessCallback = {
                wasInitialized = true
                onSetupCompleted?.invoke()
            },
            onFailureCallback = {
                wasInitialized = false
                onSetupFailure?.invoke()
            }
        )
    }

    fun onConfigurationChange() {
        wasInitialized = false
        Log.e("AppConfig", "Changed")
        val langCode = LocaleHelper.getLanguage().locale
        val langName = LocaleHelper.getLanguage().name
        SessionLibManager.updateSessionLibLocal(
            languageCode = langCode,
            languageName = langName,
            null
        )
    }

    fun wasLibInitialized(): Boolean {
        return wasInitialized
    }
   
}
```
Success and failure callback are for your use case if required or you can leave them empty.

**Why are the mentioned properties required, and what data do they contain?**<br>
Describe the purpose of all the properties used during the initialization of the session library:

- **application:** Pass your application instance because it is require for the monetization lib.
- **applicationId:** Pass your application id of the project to handle back-end.
- **versionName:** Pass your version name of the project to handle back-end.
- **versionCode:** Pass your version code of the project to handle back-end.
- **appName:** Pass your app name of the project to show that name where require in the library.
- **appPrefix:** Pass your app prefix which is provided by the back-end dev or it is there in referral link to handle session APIs.
- **languageCode:** Pass your language code of the app to handle localization.
- **languageName:** Pass your language name of the app to handle back-end language wise.
- **needToEnableLogs:** If you want to see logs of the library than pass true other wise false.
- **shouldShowAdsBeforeSession:** If you want to see ads before the session than pass `true` other wise `false`.
- **appRestartDuration:** You can update duration of the restart the app when daily limit reached.
- **isAppSingleActivityArchitecture:** If your app has a single activity, you must pass a value of `true`, By default value is `false`.
- **nextSyncTime:** You can modify the API call interval for the saved focus time. By default, value is 30 seconds.
- **isAppInXPMode:** If your app includes XP mode, you need to set this value to `true`. The default value is `false`.
- **shouldShowDoubleRevenueFeature:** Although the Double Revenue feature is controlled by the back-end, it can be forcibly disabled by setting the flag to `false`. By default, the flag is set to `true`.
- **shouldInitDefaultMonetization:** If you want to initialize the monetization library from the child, you need to set this flag to `false` and call the method `SessionLibManager.initMonetization()` to initialize it. By default, the flag is set to `true`.

<br><br>
**Step 5 : Load home page** <br>

The following method can be used to request a fragment of the home page. So it will be return fragment in `OnHomePageLoaded` event of `SessionLibManager.getSessionLibUiState()` shared flow.

```
private fun requestToLoadHomeFragment() {
        LocalDataHelper.getSessionUserInfo()?.let { user ->
            SessionLibManager.getSessionHomeFragment(
                lifecycleOwner = this,
                userInfo = user,
                characters = null,
                shouldShowAdsBeforeSession = false,
                shouldShowCharacterSelectionFromChildApp = false,
                baseAppLoadingView = activity?.findViewById(R.id.layoutAppLoaderView)
            )
        }
    }
```
**The Session library requires data**<br>
Please include this method in the `LocalDataHelper` class.

```
fun getSessionUserInfo(): SessionLibUserInfo? {
        getUserDetail()?.let { user ->
            return SessionLibUserInfo(
                userId = user.id,
                userName = user.name,
                email = user.email,
                showCycleAds = user.showCycleAds,
                canUseTransparentOverlay = user.canUseTransparentOverlay,
                isOnProduction = user.isOnProduction
            )
        }
        return null
    }
    
```
**Sample code for the HomeFragment request.**<br>
Here is an example of how to request loading the HomeFragment.

```
/** Create a new instance of SessionLibHomeFragment. **/ 
private var sessionLibHomeFragment: Fragment? = null    

/** Send a request to load SessionLibHomeFragment only if sessionLibHomeFragment is null; otherwise, load the fragment directly. **/
sessionLibHomeFragment
            ?.also { loadFragment(it) }
            ?: run {
                observeSessionEvents()
                requestToLoadHomeFragment()
            }

/** Assign the loaded library fragment to sessionLibHomeFragment for reuse later. **/
lifecycleScope.launch {
            SessionLibManager.getSessionLibUiState().collectLatest {
                when (it) {
                    is SessionLibUiState.OnHomePageLoaded -> {
                        it.fragment?.let { fragment ->
                            sessionLibHomeFragment = fragment
                            loadFragment(fragment)
                        }
                    }              
                    else -> {}
                }
            }
        }
```
## Session Module

**Session module callback observer**<br>
To load the Session Library home screen in your fragment or activity, you must first observe the session state callback provided by the library. This observation should be initialized in the `onCreate()` method of your activity or fragment not in `onCreateView()` or `onResume()` as it only needs to be set once. You may also implement additional validation based on your specific use case to load session state callback.
```
lifecycleScope.launch {
            SessionLibManager.getSessionLibUiState().collectLatest {
                when (it) {
                    is SessionLibUiState.OnHomePageLoaded -> {}
                    is SessionLibUiState.OnHomePageView -> {}
                    is SessionLibUiState.OnLibInitialized -> {}              
                    is SessionLibUiState.OnClickedOnHomeButton -> {}
                    is SessionLibUiState.OnEarnedAdditionalReward -> {}
                    is SessionLibUiState.OnEnabledDebugOption -> {}
                    is SessionLibUiState.OnEnabledDownloadFeature -> {}
                    is SessionLibUiState.OnLoadNextAssets -> {}
                    is SessionLibUiState.OnPendingRewardFaceTecVerification -> {}
                    is SessionLibUiState.OnSessionEarningData -> {}
                    is SessionLibUiState.OnSessionEnded -> {}
                    is SessionLibUiState.OnSessionGameStart -> {}
                    is SessionLibUiState.OnSessionStarted -> {}
                    is SessionLibUiState.OnTriggerCharacterSelection -> {}
                    is SessionLibUiState.OnTriggerOtherChildAppFlow -> {}
                    is SessionLibUiState.OnTriggerReferralFlow -> {}
                    is SessionLibUiState.OnCharacterSelectionDetailsPageView -> {}
                    is SessionLibUiState.OnUpdateUserEarningInfo -> {}
                    is SessionLibUiState.OnCloseAppForcefully -> {}
                    else -> {}
                }
            }
        }
```
- **OnHomePageLoaded:** You have been provided with the home fragment of the session library, which can be loaded into your base app.
- **OnHomePageView:** You have received the root view of the session library’s home page and allowing you to manage additional functionality within your base app.
- **OnLibInitialized:** This event is triggered once all libraries within the session library, including monetization and others, have been initialized.
- **OnClickedOnHomeButton:** "This event is triggered when the home page button is pressed. You can then perform additional actions based on your use case, such as removing the user statistics service or other tasks in base app.
- **OnEarnedAdditionalReward:** You have received additional reward data provided by specific modules within the session library.
- **OnLoadNextAssets:** In this event, you need to manage your session-related assets within the base app. It's returns the character ID and the current session level.
- **OnSessionEarningData:** This event returns the current session data in both object and JSONObject formats, allowing you to utilize the data as needed within your base app.
- **OnSessionEnded:** You have received this event when session is ended and also event returns the current session data in both object and JSONObject formats, allowing you to utilize the data as needed within your base app..
- **OnSessionGameStart:** You can navigate to the game page when this event is received.
- **OnSessionStarted:** You have received the root view of the session library’s session page and alert dialog page, so it's allowing you to manage additional functionality within your base app.
- **OnTriggerCharacterSelection:** If you want to integrate the character selection module from your base, you can set `shouldShowCharacterSelectionFromChildApp: true` when requesting the home page, and call the method `SessionLibManager.startSessionFromChildApp(characterId)` after a character is selected..
- **OnTriggerOtherChildAppFlow:** If you want to trigger any other flow of the base app after the session has ended, such as showing a special offer flow from the offer-wall library, you can do so accordingly.
- **OnEnabledDebugOption:** This event enables the display of the debug option icon in the base app. When the icon is clicked, you should call `SessionLibManager.openDebuggerOption()` to launch the debugging features of the monetization library.
- **OnEnabledDownloadFeature:** This event enables the display of the download feature icon in the base app. When the icon is clicked, you should call `SessionLibManager.openDownloadFeature()` to launch the download features of the monetization library.
- **OnTriggerReferralFlow:** You need to navigate to the offer page when this event is received from the 2x features, if they are enabled.
- **OnCharacterSelectionHomePageView:** You have received the root view of the session Library’s character home page and allowing you to manage additional functionality within your base app.
- **OnCharacterSelectionDetailsPageView:** You have received the root view of the session Library’s character selection details page and allowing you to manage additional functionality within your base app.
- **OnPendingRewardFaceTecVerification:** Use this event to verify the pending reward flow with FaceTec. After verification, report the result to the session library by invoking `SessionLibManager.updateFaceTecStatus(true/false)`.
- **OnUpdateUserEarningInfo:** You need to call the `getUser()` API within this event to retrieve the updated user earnings data.
- **OnCloseAppForcefully:** In case of any security concerns, the application can be forcibly closed to ensure user safety and data protection.

**Send the Intent data to the Session Library**<br>
You need to pass intent data to the session library to handle features such as Double Revenue, Special Offers, and others. Ensure that you call the method `SessionLibManager.onNewIntent(intent)` within the `onNewIntent()` override method, do not simply replace the existing code.
```
override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        SessionLibManager.onNewIntent(intent)
    }
```

## Game Module
In this module, you need to implement the game-playing functionality with handling user interactions and displaying data in child app. However, all API calls should be managed within the session library. So, here are the steps to follow.

**Step 1 : Game builder initialization**<br>
You need to create an instance of the Session Library’s game module as shown below:
```
 val gameBuilder = SessionLibGameBuilder(mLifecycleOwner = this, nextSyncTime = 15).build()
```
- **mLifecycleOwner:** Pass lifecycle owner of your fragment.
- **nextSyncTime:** You can modify the duration between consecutive API calls (default value: 15 seconds).

**Step 2 : Start/End game**<br>
You can initiate and terminate the API calls for the game module using the two methods shown below.
```
 gameBuilder?.startGame()
 gameBuilder?.endGame()
```

**Step 3 : Game module callback observer**<br>
This observation should be initialized in the `onCreate()` method of your activity or fragment not in `onCreateView()` or `onResume()` as it only needs to be set once.
```
lifecycleScope.launch {
            gameBuilder?.getSessionLibGameUiState()?.collectLatest {
                when (it) {
                    is SessionLibGameUiState.OnGameStarted -> {}            
                    is SessionLibGameUiState.OnGameEnded -> {}
                    is SessionLibGameUiState.OnGameError -> {}
                    is SessionLibGameUiState.OnGameUpdatedData -> {}
                    is SessionLibGameUiState.OnHideLoadingView -> {}
                    is SessionLibGameUiState.OnShowLoadingView -> {}
                }
            }
        }
```
- **OnGameStarted:** You can start your game from this point and also retrieve the current session data object. This event is triggered when the start session API calls get successfully.
- **OnGameEnded:** You can display the reward dialog from this point, and it also returns the current session data.
- **OnGameError:** You will receive error messages corresponding to the status of different API calls.
- **OnGameUpdatedData:** You will receive updated data in this event, allowing you to refresh the data within the child app (This event is triggered based on your nextSyncTime=15).
- **OnHideLoadingView:** You can display a loading view based on your use cases because this event return status of different API calls.
- **OnShowLoadingView:** You can hide a loading view based on your use cases because this event return status of different API calls.

## Config assets and override files/string/colors
Below, I've detailed how to configure assets, and how to override layouts and string resources.

**Config assets**<br>
You can configure assets according to your app’s design using the style shown below.
```
<style name="Session.Lib.Theme" parent="">
    <item name="sessionLibBackground">@drawable/session_lib_window_background</item>
    <item name="sessionLibIconLogo">@drawable/session_lib_app_logo</item>
    <item name="sessionLibIconEndSession">@drawable/session_lib_icon_end_session</item>
    <item name="sessionLibIconReward">@drawable/session_lib_icon_reward</item>
    <item name="sessionLibIconMilestoneReward">@drawable/session_lib_icon_reward</item>
    <item name="sessionLibIconRevenueEarnMore">@drawable/session_lib_double_revenue_earn_more</item>
    <item name="sessionLibIconRevenueDownloadFeature">@drawable/session_lib_double_revenue_download_feature</item>
    <item name="sessionLibIconRevenueReferralProgram">@drawable/session_lib_double_revenue_referral_program</item>
</style>
```
**Override string**<br>
You can customize or override string resources based on the context of your application.
```
<string name="session_lib_earning_overlay_message">You are progressing wonderfully! and this reward marks another exciting moment in your journey!</string>
<string name="session_lib_end_session_page_title">Ending Session?</string>
<string name="session_lib_end_session_page_subtitle">You are so close!</string>
<string name="session_lib_end_session_page_message">Session complete! Looking forward to our next adventure. Until then, stay sharp, and see you in the realms soon!</string>
<string name="session_lib_session_lib_end_session_page_button_text">Continue</string>
<string name="session_lib_reward_page_title">Congrats</string>
<string name="session_lib_reward_page_subtitle">Unleashed growth, unstoppable strength!</string>
<string name="session_lib_reward_page_message">Thanks for spending time with us! Your journey doesn\'t end here—come back soon for more awesome discoveries and fun. We can\'t wait to see you again!</string>
<string name="session_lib_reward_page_button_text">Reward</string>
```
**Override colors**<br>
You can override colors resources based on the app design.
```
<color name="sessionLibColorTertiary">#FEB71A</color>
<color name="sessionLibColorTertiaryVariant">#ff480f</color>
```

**Essential considerations for overriding layouts**<br>
You can override the layout of the Session Library to match your app’s design, but certain areas require special attention, as outlined below:
- **Do not change the IDs of any widgets**, as this may lead to issues such as type casting errors or broken functionality.
- **If a widget is not required**, you may remove or hide that part of the layout instead of modifying its structure.
- **You are free to reposition widgets** to better match your app's design, as long as their IDs and required structure are preserved.
- **Event callbacks are provided** with both the parent view and associated data class, enabling you to implement additional functionality within the child app.

## Session-related elements need to be removed from the base app (Optional)
You need to remove all components related to the session module from the base app. This includes service classes, builder classes, interfaces, view models, repositories, API endpoints, model classes, string resources, layout files, and any other remaining elements associated with the session module.
