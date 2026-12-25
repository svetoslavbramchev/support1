package com.support.play.module.foundation.base

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch

internal abstract class SessionLibAdvanceBaseViewModel<INTENT : SessionLibViewIntent, STATE : SessionLibViewState>(
    defaultValue: STATE
) :
    ViewModel() {

    var showProgress = MutableLiveData<Boolean?>()

    private var _customLoadingMsg = MutableLiveData<String?>()

    var toast = MutableLiveData<String?>()

    val customMessage: String? get() = _customLoadingMsg.value

    lateinit var lifecycleOwner: LifecycleOwner

    open fun init() {}

    val _state = StateReducerFlow(
        initialState = defaultValue, reduceState = ::reduceState, scope = viewModelScope
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    fun renderState(collector: suspend (value: STATE) -> Unit) {
        viewModelScope.launch {
            _state.mapLatest(collector).buffer(0).collect()
        }
    }


    abstract fun reduceState(
        currentState: STATE,
        event: INTENT,
    ): STATE

    fun toast(msg: String) {
        toast.postValue(msg)
    }

    fun launchOnUI(block: suspend CoroutineScope.() -> Unit) {
        viewModelScope.launch { block() }
    }

    fun showProgress() {
        _customLoadingMsg.postValue(null)
        showProgress.postValue(true)
    }

    fun showProgress(msg: String) {
        _customLoadingMsg.postValue(msg)
        showProgress.postValue(true)
    }

    fun hideProgress() {
        _customLoadingMsg.postValue(null)
        showProgress.postValue(false)
    }


    var apiProgress: MutableLiveData<Boolean> = MutableLiveData()
    var apiError: MutableLiveData<String?> = MutableLiveData()
    var apiSuccess: MutableLiveData<String?> = MutableLiveData()

    var jobs = HashMap<String, Job>()

    fun onError(message: String?) {
        apiError.postValue(message)
    }

    fun onResponse(message: String?) {
        apiSuccess.postValue(message)
    }

    fun addNewJob(name: String, job: Job) {
        this.jobs[name] = job
    }

    override fun onCleared() {
        super.onCleared()
        jobs.forEach { it.value.cancel() }
    }

    enum class LoadingType {
        SESSION_END,
        START_NEW_SESSION,
        GET_ONGOING_SESSION,
        SYNC_FOCUS_TIME,
        GET_CYCLE_AD_REWARD,
        CLAIM_SESSION_MILESTONE,
        GET_SESSION_LIB_CONFIG,
        GET_NEW_APPS_CONFIG,
        GET_CHEST_CONFIG,
        GET_GIVEAWAY_CONFIG,
        GET_GIVEAWAY_USERS,
        LEVEL_UP,
        EMPTY_STATE
    }

    enum class LoadingState {
        PROCESSING,
        COMPLETED,
        ERROR,
        RELOAD,
        SECURITY_ERROR,
        NONE
    }
}