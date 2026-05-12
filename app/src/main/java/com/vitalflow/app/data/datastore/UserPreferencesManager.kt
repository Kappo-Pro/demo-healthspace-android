package com.vitalflow.app.data.datastore


import android.content.Context
import android.os.Bundle
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.vitalflow.app.data.model.beam.PatientResultsBeam
import com.vitalflow.app.data.model.response.InviteCodeResponse
import com.vitalflow.app.data.model.response.LetsMoveCreateSessionResponse
import com.vitalflow.app.data.model.response.ProgramExercise
import com.vitalflow.app.data.model.response.ProgramResponse
import com.vitalflow.app.data.model.response.RegisterationResponse
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.model.response.SessionResponse
import com.vitalflow.app.data.model.response.UserResponse
import com.vitalflow.app.utils.Constants
import com.vitalflow.app.utils.Constants.BEARER_TOKEN
import com.vitalflow.app.utils.Constants.CHOOSE_CAMERA_TYPE_KEY
import com.vitalflow.app.utils.Constants.CONDITION
import com.vitalflow.app.utils.Constants.EMAIL
import com.vitalflow.app.utils.Constants.INTAKE_IS_COMPLETED_KEY
import com.vitalflow.app.utils.Constants.INTAKE_PLAN_CURRENT_POSITION_KEY
import com.vitalflow.app.utils.Constants.INTAKE_PLAN_TYPE_KEY
import com.vitalflow.app.utils.Constants.INVITE_CODE
import com.vitalflow.app.utils.Constants.IS_REMEMBER_ME_CHECKED
import com.vitalflow.app.utils.Constants.LETSMOVE_FIRST_SCREEN_FROM_KEY
import com.vitalflow.app.utils.Constants.LETS_MOVE_CAMERA_NAVIGATION_FROM_KEY
import com.vitalflow.app.utils.Constants.LETS_MOVE_EXERCISES_LIST_RESPONSE_KEY
import com.vitalflow.app.utils.Constants.LETS_MOVE_PROGRAM_RESPONSE
import com.vitalflow.app.utils.Constants.LETS_MOVE_SELECTED_SESSION_EXERCISES
import com.vitalflow.app.utils.Constants.LETS_MOVE_SESSION_RESPONSE
import com.vitalflow.app.utils.Constants.LETS_MOVE_TIMER_DURATION
import com.vitalflow.app.utils.Constants.LOGIN
import com.vitalflow.app.utils.Constants.NAV_TYPE
import com.vitalflow.app.utils.Constants.OMNIROM_CAMERA_NAVIGATION_FROM_KEY
import com.vitalflow.app.utils.Constants.PAIN_LEVEL
import com.vitalflow.app.utils.Constants.PASSWORD
import com.vitalflow.app.utils.Constants.PRGORAM_JSON
import com.vitalflow.app.utils.Constants.PROGRAM_RESPONSE
import com.vitalflow.app.utils.Constants.REFRESH_TOKEN
import com.vitalflow.app.utils.Constants.ROM_ALL_PROGRAM
import com.vitalflow.app.utils.Constants.ROM_COMPLETED_EXERCISES_LIST_RESPONSE
import com.vitalflow.app.utils.Constants.ROM_MANUAL_KEY
import com.vitalflow.app.utils.Constants.ROM_SELECTED_COMPLETED
import com.vitalflow.app.utils.Constants.ROM_SELECTED_PROGRAM_IN_EXER_LIST_RESPONSE
import com.vitalflow.app.utils.Constants.ROM_SELECTED_SESSION_EXERCISES
import com.vitalflow.app.utils.Constants.SELECTED_SESSION_EXERCISES
import com.vitalflow.app.utils.Constants.SELECTED_USER_DETAILS
import com.vitalflow.app.utils.Constants.SESSION_RESPONSE
import com.vitalflow.app.utils.Constants.TIMER_DURATION
import com.vitalflow.app.utils.Constants.USER_DETAILS
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "care_space_data_store")


class UserPreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
){


    private val dataStore = context.dataStore

    private val EMAIL_KEY = stringPreferencesKey(EMAIL)
    private val PASSWORD_KEY = stringPreferencesKey(PASSWORD)
    private val INVITE_CODE_KEY = stringPreferencesKey(INVITE_CODE)
    private val LOGIN_CODE_KEY = stringPreferencesKey(LOGIN)
    private val USER_DETAILS_KEY = stringPreferencesKey(USER_DETAILS)
    private val SELECT_USER_DETAILS_KEY = stringPreferencesKey(SELECTED_USER_DETAILS)
    private val BEARER_TOKEN_KEY = stringPreferencesKey(BEARER_TOKEN)
    private val REFRESH_TOKEN_KEY = stringPreferencesKey(REFRESH_TOKEN)
    private val TIMER_DURATION_KEY = stringPreferencesKey(TIMER_DURATION)
    private val LETS_MOVE_TIMER_DURATION_KEY = stringPreferencesKey(LETS_MOVE_TIMER_DURATION)
    private val IS_REMEMBER_ME_KEY = booleanPreferencesKey(IS_REMEMBER_ME_CHECKED)


    private val SESSION_CODE_KEY = stringPreferencesKey(SESSION_RESPONSE)
    private val IS_LAST_PROGRAM_KEY = booleanPreferencesKey(Constants.IS_LAST_PROGRAM)
    private val IS_WELCOME_SHOWN_KEY = booleanPreferencesKey(Constants.IS_WELCOME_SHOWN)
    private val PROGRAM_RESPONSE__KEY = stringPreferencesKey(PROGRAM_RESPONSE)
    private val ROM_SELECTED_SESSION_EXERCISES_KEY = stringPreferencesKey(ROM_SELECTED_SESSION_EXERCISES)
    private val ROM_COMPLETED_EXERCISES_LIST_KEY = stringPreferencesKey(ROM_COMPLETED_EXERCISES_LIST_RESPONSE)
    private val ROM_SELECTED_PROGRAM_IN_EXER_LIST_KEY = stringPreferencesKey(ROM_SELECTED_PROGRAM_IN_EXER_LIST_RESPONSE)
    private val ROM_ALL_PROGRAM_KEY = stringPreferencesKey(ROM_ALL_PROGRAM)
    private val ROM_SELECTED_COMPLETED_KEY = stringPreferencesKey(ROM_SELECTED_COMPLETED)
    private val ROM_MANUAL = booleanPreferencesKey(ROM_MANUAL_KEY)
    private val SELECTED_SESSION_EXERCISES_KEY = stringPreferencesKey(SELECTED_SESSION_EXERCISES)
    private val LETS_MOVE_SESSION_RESPONSE_KEY = stringPreferencesKey(LETS_MOVE_SESSION_RESPONSE)
    private val LETS_MOVE_PROGRAM_RESPONSE__KEY = stringPreferencesKey(LETS_MOVE_PROGRAM_RESPONSE)
    private val  LETS_MOVE_SELECTED_SESSION_EXERCISES_KEY = stringPreferencesKey(LETS_MOVE_SELECTED_SESSION_EXERCISES)
    private val  LETS_MOVE_EXERCISES_LIST_KEY = stringPreferencesKey(LETS_MOVE_EXERCISES_LIST_RESPONSE_KEY)
    private val  LETS_MOVE_SELECTED_PROGRAM_IN_EXER_LIST_KEY = stringPreferencesKey(Constants.LETS_MOVE_SELECTED_PROGRAM_IN_EXER_LIST_KEY)

    private val  LETS_MOVE_CAMERA_NAVIGATION_FROM = stringPreferencesKey(LETS_MOVE_CAMERA_NAVIGATION_FROM_KEY)
    private val  LETS_MOVE_CAMERA_NAVIGATION_FROM_DATA = stringPreferencesKey(Constants.LETS_MOVE_CAMERA_NAVIGATION_FROM_DATA_KEY)
    private val  OMNIROM_CAMERA_NAVIGATION_FROM = stringPreferencesKey(OMNIROM_CAMERA_NAVIGATION_FROM_KEY)
    private val  OMNIROM_FIRST_SCREEN_FROM = stringPreferencesKey(OMNIROM_CAMERA_NAVIGATION_FROM_KEY)
    private val  LETSMOVE_FIRST_SCREEN_FROM = stringPreferencesKey(LETSMOVE_FIRST_SCREEN_FROM_KEY)

    private val INTAKE_PLAN_TYPE = stringPreferencesKey(INTAKE_PLAN_TYPE_KEY)
    private val INTAKE_PLAN_CURRENT_POSITION = stringPreferencesKey(INTAKE_PLAN_CURRENT_POSITION_KEY)
    private val INTAKE_IS_COMPLETED = booleanPreferencesKey(INTAKE_IS_COMPLETED_KEY)
    private val CHOOSE_CAMERA_TYPE = booleanPreferencesKey(CHOOSE_CAMERA_TYPE_KEY)


    val loginCredentialsFlow: Flow<Pair<String?, String?>> = context.dataStore.data.map { preferences ->
        val email = preferences[EMAIL_KEY]
        val password = preferences[PASSWORD_KEY]
        Pair(email, password)
    }

    val inviteCodeFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[INVITE_CODE_KEY]
    }

    val loginCodeFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[LOGIN_CODE_KEY]
    }

    val userDetailsFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USER_DETAILS_KEY]
    }

    val selectedUserDetailsFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[SELECT_USER_DETAILS_KEY]
    }

    val sessionDetailsFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[SESSION_CODE_KEY]
    }

    val programDetailsFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[PROGRAM_RESPONSE__KEY]
    }

    val selectedProgramDetailsFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[SELECTED_SESSION_EXERCISES_KEY]
    }

    val selectedRomProgramInExecFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[ROM_SELECTED_PROGRAM_IN_EXER_LIST_KEY]
    }

    val completedRomExerciseFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[ROM_COMPLETED_EXERCISES_LIST_KEY]
    }

    val selectedROMExerciseFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[ROM_SELECTED_SESSION_EXERCISES_KEY]
    }

    val romAllPrgoramFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[ROM_ALL_PROGRAM_KEY]
    }

    val romSelectedCompletedFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[ROM_SELECTED_COMPLETED_KEY]
    }

    val letsmoveSessionDetailsFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[LETS_MOVE_SESSION_RESPONSE_KEY]
    }

    val letsmoveSelectedProgramDetailsFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[LETS_MOVE_PROGRAM_RESPONSE__KEY]
    }

    val selectedLetsMoveExerciseFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[LETS_MOVE_SELECTED_SESSION_EXERCISES_KEY]
    }

    val selectedLetsMoveProgramInExecFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[LETS_MOVE_SELECTED_PROGRAM_IN_EXER_LIST_KEY]
    }

    val completedLetsMoveExerciseFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[LETS_MOVE_EXERCISES_LIST_KEY]
    }

    val romManualFlow: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[ROM_MANUAL] ?: false }

    suspend fun saveInviteCodeResponse(response: InviteCodeResponse) {
        context.dataStore.edit { preferences ->
            val responseString = Gson().toJson(response)
            preferences[INVITE_CODE_KEY] = responseString
        }
    }

    suspend fun saveLoginCredentials(email: String, password: String) {
        context.dataStore.edit { preferences ->
            preferences[EMAIL_KEY] = email
            preferences[PASSWORD_KEY] = password
        }
    }

    suspend fun saveLoginResponse(response: RegisterationResponse) {
        context.dataStore.edit { preferences ->
            val responseString = Gson().toJson(response)
            preferences[LOGIN_CODE_KEY] = responseString
        }
    }

    suspend fun saveUserDetails(response: UserResponse) {
        context.dataStore.edit { preferences ->
            val responseString = Gson().toJson(response)
            preferences[USER_DETAILS_KEY] = responseString
        }
    }

    suspend fun saveSelectedUserDetails(response: SelectedUserDetails) {
        context.dataStore.edit { preferences ->
            val responseString = Gson().toJson(response)
            preferences[SELECT_USER_DETAILS_KEY] = responseString
        }
    }

    suspend fun saveSession(response: SessionResponse?) {
        context.dataStore.edit { preferences ->
            val responseString = Gson().toJson(response)
            preferences[SESSION_CODE_KEY] = responseString
        }
    }



    suspend fun saveCompletedProgram(response: ProgramResponse.Exercise?) {
        context.dataStore.edit { preferences ->
            val responseString = Gson().toJson(response)
            preferences[PROGRAM_RESPONSE__KEY] = responseString
        }
    }
    suspend fun saveExercisesInSession(response: List<ProgramResponse.Exercise?>) {
        context.dataStore.edit { preferences ->
            val responseString = Gson().toJson(response)
            preferences[SELECTED_SESSION_EXERCISES_KEY] = responseString
        }
    }


    suspend fun saveROMExercisesInSession(response: List<ProgramResponse.Exercise>?) {
        context.dataStore.edit { preferences ->
            val responseString = Gson().toJson(response)
            preferences[ROM_SELECTED_SESSION_EXERCISES_KEY] = responseString
        }
    }

    suspend fun saveROMCompletedExercisesList(response: List<String>?) {
        context.dataStore.edit { preferences ->
            val responseString = Gson().toJson(response)
            preferences[ROM_COMPLETED_EXERCISES_LIST_KEY] = responseString
        }
    }
    suspend fun saveSelectedProgramROM(response: ProgramResponse.Exercise?) {
        context.dataStore.edit { preferences ->
            val responseString = Gson().toJson(response)
            preferences[ROM_SELECTED_PROGRAM_IN_EXER_LIST_KEY] = responseString
        }
    }
    suspend fun saveAllRomProgramResponse(response: PatientResultsBeam?) {
        context.dataStore.edit { preferences ->
            val responseString = Gson().toJson(response)
            preferences[ROM_ALL_PROGRAM_KEY] = responseString
        }
    }

    suspend fun saveSelectedRomProgramResponse(response: ProgramResponse.Exercise?) {
        context.dataStore.edit { preferences ->
            val responseString = Gson().toJson(response)
            preferences[ROM_SELECTED_COMPLETED_KEY] = responseString
        }
    }

    suspend fun saveLetsMoveSession(response: LetsMoveCreateSessionResponse?) {
        context.dataStore.edit { preferences ->
            val responseString = Gson().toJson(response)
            preferences[LETS_MOVE_SESSION_RESPONSE_KEY] = responseString
        }
    }
    suspend fun saveSelectedLetsProgramExecInExecList(response: ProgramExercise?) {
        context.dataStore.edit { preferences ->
            val responseString = Gson().toJson(response)
            preferences[LETS_MOVE_SELECTED_PROGRAM_IN_EXER_LIST_KEY] = responseString
        }
    }
    suspend fun saveSelectedLetsProgram(response: ProgramExercise?) {
        context.dataStore.edit { preferences ->
            val responseString = Gson().toJson(response)
            preferences[LETS_MOVE_PROGRAM_RESPONSE__KEY] = responseString
        }
    }

    suspend fun saveLetsMoveExercisesInSession(response: List<ProgramExercise>?) {
        context.dataStore.edit { preferences ->
            val responseString = Gson().toJson(response)
            preferences[LETS_MOVE_SELECTED_SESSION_EXERCISES_KEY] = responseString
        }
    }

    suspend fun saveLetsMoveCompletedExercisesList(response: List<String>?) {
        context.dataStore.edit { preferences ->
            val responseString = Gson().toJson(response)
            preferences[LETS_MOVE_EXERCISES_LIST_KEY] = responseString
        }
    }

    suspend fun saveBearerToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[BEARER_TOKEN_KEY] = token
        }
    }

    suspend fun getToken(): String {
        val preferences = context.dataStore.data.first()
        return preferences[BEARER_TOKEN_KEY] ?: ""
    }

    suspend fun saveRefreshToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[REFRESH_TOKEN_KEY] = token
        }
    }

    suspend fun getRefreshToken(): String {
        val preferences = context.dataStore.data.first()
        return preferences[REFRESH_TOKEN_KEY] ?: ""
    }

    suspend fun isLastProgram(isLast : Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_LAST_PROGRAM_KEY] = isLast
        }
    }

    suspend fun getIsLastProgram(): Boolean {
        val preferences = context.dataStore.data.first()
        return preferences[IS_LAST_PROGRAM_KEY] ?: false
    }

    suspend fun isWelcomeShown(isLast : Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_WELCOME_SHOWN_KEY] = isLast
        }
    }

    suspend fun getIsWelcomeShown(): Boolean {
        val preferences = context.dataStore.data.first()
        return preferences[IS_WELCOME_SHOWN_KEY] ?: false
    }

    suspend fun saveTimer(timerSec: String) {
        context.dataStore.edit { preferences ->
            preferences[TIMER_DURATION_KEY] = timerSec
        }
    }

    suspend fun saveThreeValues(intakePlanType: String, intakePlanCurrentPosition: String, intakeIsCompleted: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[INTAKE_PLAN_TYPE] = intakePlanType
            preferences[INTAKE_PLAN_CURRENT_POSITION] = intakePlanCurrentPosition
            preferences[INTAKE_IS_COMPLETED] = intakeIsCompleted
        }
    }

    suspend fun getThreeValues(): Triple<String?, String?, Boolean?> {
        val preferences = context.dataStore.data.first()
        val intakePlanType = preferences[INTAKE_PLAN_TYPE]
        val intakePlanCurrentPosition = preferences[INTAKE_PLAN_CURRENT_POSITION]
        val intakeIsCompleted = preferences[INTAKE_IS_COMPLETED]
        return Triple(intakePlanType, intakePlanCurrentPosition, intakeIsCompleted)
    }

    suspend fun getTimer(): String {
        val preferences = context.dataStore.data.first()
        return preferences[TIMER_DURATION_KEY] ?: "5000"
    }

    suspend fun letsMoveSaveTimer(timerSec: String) {
        context.dataStore.edit { preferences ->
            preferences[LETS_MOVE_TIMER_DURATION_KEY] = timerSec
        }
    }

    suspend fun getLetsMoveTimer(): String {
        val preferences = context.dataStore.data.first()
        return preferences[LETS_MOVE_TIMER_DURATION_KEY] ?: "5000"
    }

    suspend fun saveLetsmoveCameraNaivgationData(bundle: Bundle) {
        val PRGORAM_JSON = stringPreferencesKey(PRGORAM_JSON)
        val PAIN_LEVEL = intPreferencesKey(PAIN_LEVEL)
        val CONDITION = stringPreferencesKey(CONDITION)
        val NAV_TYPE = stringPreferencesKey(NAV_TYPE)

        context.dataStore.edit { preferences ->
            preferences[PRGORAM_JSON] = bundle.getString("program_json") ?: ""
            preferences[PAIN_LEVEL] = bundle.getInt("pain_level") ?: -1
            preferences[CONDITION] = bundle.getString("condition") ?: ""
            preferences[NAV_TYPE] = bundle.getString("nav_type") ?: ""
        }
    }



    suspend fun getLetsmoveCameraNaivgationData(): Bundle {
        val preferences = context.dataStore.data.first()

        val PRGORAM_JSON = stringPreferencesKey(PRGORAM_JSON)
        val PAIN_LEVEL = intPreferencesKey(PAIN_LEVEL)
        val CONDITION = stringPreferencesKey(CONDITION)
        val NAV_TYPE = stringPreferencesKey(NAV_TYPE)

        return Bundle().apply {
            putString("program_json", preferences[PRGORAM_JSON])
            putInt("pain_level", preferences[PAIN_LEVEL] ?: -1)
            putString("condition", preferences[CONDITION])
            putString("nav_type", preferences[NAV_TYPE])
        }
    }



    suspend fun saveLetsMoveCameraNavigation(from: String) {
        context.dataStore.edit { preferences ->
            preferences[LETS_MOVE_CAMERA_NAVIGATION_FROM] = from
        }
    }

    suspend fun getLetsMoveCameraNavigation(): String? {
        val preferences = context.dataStore.data.first()
        return preferences[LETS_MOVE_CAMERA_NAVIGATION_FROM]
    }

    suspend fun saveOmniRomCameraNavigation(from: String) {
        context.dataStore.edit { preferences ->
            preferences[OMNIROM_CAMERA_NAVIGATION_FROM] = from
        }
    }

    suspend fun getOmniROmCameraNavigation(): String? {
        val preferences = context.dataStore.data.first()
        return preferences[OMNIROM_CAMERA_NAVIGATION_FROM]
    }

    suspend fun saveOmniRomFirstNavigation(from: String) {
        context.dataStore.edit { preferences ->
            preferences[OMNIROM_FIRST_SCREEN_FROM] = from
        }
    }

    suspend fun getOmniROmFirstNavigation(): String? {
        val preferences = context.dataStore.data.first()
        return preferences[OMNIROM_FIRST_SCREEN_FROM]
    }

    suspend fun saveLetsMoveFirstNavigation(from: String) {
        context.dataStore.edit { preferences ->
            preferences[LETSMOVE_FIRST_SCREEN_FROM] = from
        }
    }

    suspend fun getLetsMoveFirstNavigation(): String? {
        val preferences = context.dataStore.data.first()
        return preferences[LETSMOVE_FIRST_SCREEN_FROM]
    }



    suspend fun clearLoginAndUserDetails() {
        context.dataStore.edit { preferences ->
            preferences.remove(LOGIN_CODE_KEY)
            preferences.remove(USER_DETAILS_KEY)
            preferences.remove(SELECT_USER_DETAILS_KEY)
            preferences.remove(BEARER_TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
            preferences.remove(SESSION_CODE_KEY)
            preferences.remove(PROGRAM_RESPONSE__KEY)
            preferences.remove(SELECTED_SESSION_EXERCISES_KEY)
            preferences.remove(ROM_COMPLETED_EXERCISES_LIST_KEY)
            preferences.remove(ROM_SELECTED_PROGRAM_IN_EXER_LIST_KEY)
            preferences.remove(ROM_SELECTED_SESSION_EXERCISES_KEY)
            preferences.remove(ROM_SELECTED_COMPLETED_KEY)
            preferences.remove(ROM_ALL_PROGRAM_KEY)
            preferences.remove(ROM_MANUAL)
            preferences.remove(IS_LAST_PROGRAM_KEY)
            preferences.remove(IS_WELCOME_SHOWN_KEY)
            preferences.remove(TIMER_DURATION_KEY)
            preferences.remove(LETS_MOVE_TIMER_DURATION_KEY)
            preferences.remove(LETS_MOVE_SESSION_RESPONSE_KEY)
            preferences.remove(LETS_MOVE_EXERCISES_LIST_KEY)
            preferences.remove(LETS_MOVE_SELECTED_PROGRAM_IN_EXER_LIST_KEY)
            preferences.remove(LETS_MOVE_CAMERA_NAVIGATION_FROM)
            preferences.remove(LETS_MOVE_CAMERA_NAVIGATION_FROM_DATA)
            preferences.remove(OMNIROM_CAMERA_NAVIGATION_FROM)
            preferences.remove(OMNIROM_FIRST_SCREEN_FROM)
            preferences.remove(LETSMOVE_FIRST_SCREEN_FROM)
            preferences.remove(INTAKE_PLAN_TYPE)
            preferences.remove(INTAKE_PLAN_CURRENT_POSITION)
            preferences.remove(INTAKE_IS_COMPLETED)
            preferences.remove(CHOOSE_CAMERA_TYPE)
        }
    }

    suspend fun clearLoginCredentials() {
        dataStore.edit { preferences ->
            preferences.remove(EMAIL_KEY)
            preferences.remove(PASSWORD_KEY)
        }
    }
    suspend fun saveRememberMeState(isChecked: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_REMEMBER_ME_KEY] = isChecked
        }
    }

    suspend fun getRememberMeState(): Boolean {
        val preferences = context.dataStore.data.first()
        return preferences[IS_REMEMBER_ME_KEY] ?: false
    }

    suspend fun saveRomManualFlow(isChecked: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ROM_MANUAL] = isChecked
        }
    }

    suspend fun getRomManualFlow(): Boolean {
        val preferences = context.dataStore.data.first()
        return preferences[ROM_MANUAL] ?: false
    }

    suspend fun saveCameraType(isFrontCam: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[CHOOSE_CAMERA_TYPE] = isFrontCam
        }
    }

    suspend fun getCameraType(): Boolean {
        val preferences = context.dataStore.data.first()
        return preferences[CHOOSE_CAMERA_TYPE] ?: true
    }

    suspend fun clearProgramDetails() {
        dataStore.edit { preferences ->
            preferences.remove(PROGRAM_RESPONSE__KEY)
       //     preferences.remove(SELECTED_SESSION_EXERCISES_KEY)
            preferences.remove(IS_LAST_PROGRAM_KEY)
            preferences.remove(TIMER_DURATION_KEY)
            preferences.remove(ROM_COMPLETED_EXERCISES_LIST_KEY)
            preferences.remove(ROM_SELECTED_PROGRAM_IN_EXER_LIST_KEY)
            preferences.remove(ROM_SELECTED_SESSION_EXERCISES_KEY)
            preferences.remove(OMNIROM_CAMERA_NAVIGATION_FROM)
            preferences.remove(OMNIROM_FIRST_SCREEN_FROM)
            preferences.remove(ROM_SELECTED_COMPLETED_KEY)
            preferences.remove(ROM_ALL_PROGRAM_KEY)
            preferences.remove(ROM_MANUAL)
            preferences.remove(ROM_MANUAL)
        }
    }

    suspend fun clearLetsMoveProgramDetails() {
        dataStore.edit { preferences ->
            preferences.remove(LETS_MOVE_PROGRAM_RESPONSE__KEY)
            //     preferences.remove(SELECTED_SESSION_EXERCISES_KEY)
            preferences.remove(LETS_MOVE_SESSION_RESPONSE_KEY)
            preferences.remove(LETS_MOVE_TIMER_DURATION_KEY)
            preferences.remove(LETS_MOVE_EXERCISES_LIST_KEY)
            preferences.remove(LETS_MOVE_SELECTED_PROGRAM_IN_EXER_LIST_KEY)
            preferences.remove(LETS_MOVE_CAMERA_NAVIGATION_FROM)
            preferences.remove(LETS_MOVE_CAMERA_NAVIGATION_FROM_DATA)
            preferences.remove(LETSMOVE_FIRST_SCREEN_FROM)
        }
    }

    suspend fun clearLetsMoveNavigation(){
        dataStore.edit { preferences ->
            preferences.remove(LETS_MOVE_CAMERA_NAVIGATION_FROM)
            preferences.remove(LETS_MOVE_CAMERA_NAVIGATION_FROM_DATA)
        }
    }
}
