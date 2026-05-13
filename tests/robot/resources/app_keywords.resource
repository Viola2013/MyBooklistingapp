*** Settings ***
Library           AppiumLibrary

*** Variables ***
${REMOTE_URL}     http://127.0.0.1:4723
${PLATFORM_NAME}  Android
${DEVICE_NAME}    R58N109C91Y
${APP_PACKAGE}    com.example.android.mybooklistingapp
${APP_ACTIVITY}   com.example.android.mybooklistingapp.WelcomeActivity
${SEARCH_BUTTON}  Search

*** Keywords ***
Open Book Finder App
    Open Application    ${REMOTE_URL}    platformName=${PLATFORM_NAME}    deviceName=${DEVICE_NAME}    appPackage=${APP_PACKAGE}    appActivity=${APP_ACTIVITY}    automationName=UiAutomator2    noReset=false

Close Book Finder App
    Close Application

Start Application And Navigate To Main
    Open Book Finder App
    ${is_welcome}=    Run Keyword And Return Status    Wait Until Element Is Visible    id=${APP_PACKAGE}:id/btn_get_started    timeout=10s
    IF    ${is_welcome}
        Click Element    id=${APP_PACKAGE}:id/btn_get_started
    END
    Wait Until Element Is Visible    id=${APP_PACKAGE}:id/edit_text    timeout=15s

Search For Book
    [Arguments]    ${query}
    Wait Until Element Is Visible    id=${APP_PACKAGE}:id/edit_text    timeout=10s
    Click Element    id=${APP_PACKAGE}:id/edit_text
    Clear Text    id=${APP_PACKAGE}:id/edit_text
    Input Text    id=${APP_PACKAGE}:id/edit_text    ${query}
    Wait Until Keyword Succeeds    5s    1s    Element Text Should Be    id=${APP_PACKAGE}:id/edit_text    ${query}
    # Trigger search multiple ways to be safe
    Wait Until Keyword Succeeds    30s    5s    Trigger Search Action And Confirm Transition

Trigger Search Action And Confirm Transition
    # Try triggering search via button click first (most reliable if visible)
    ${status}=    Run Keyword And Return Status    Trigger Click Search Button
    IF    ${status}
        ${started}=    Run Keyword And Return Status    Wait Until Element Is Visible    id=${APP_PACKAGE}:id/progress_indicator    timeout=3s
        Return From Keyword If    ${started}    ${TRUE}
    END

    # Backup: try Enter key
    Run Keyword And Ignore Error    Press Keycode    66
    ${started}=    Run Keyword And Return Status    Wait Until Element Is Visible    id=${APP_PACKAGE}:id/progress_indicator    timeout=3s
    Return From Keyword If    ${started}    ${TRUE}

    # If still not started, hide keyboard and try button again
    Run Keyword And Ignore Error    Hide Keyboard
    Wait Until Element Is Visible    id=${APP_PACKAGE}:id/search_btn    timeout=5s
    Click Element    id=${APP_PACKAGE}:id/search_btn

    # Final confirmation
    Wait Until Keyword Succeeds    15s    1s    Search Transition Started

Trigger Click Search Button
    # Only clicks if the button is currently visible
    Expect Element    id=${APP_PACKAGE}:id/search_btn    visible
    Click Element    id=${APP_PACKAGE}:id/search_btn

Search Transition Started
    # A search is considered started if:
    # - Progress indicator is visible
    # - OR Instruction text has disappeared or changed
    ${is_searching}=    Run Keyword And Return Status    Expect Element    id=${APP_PACKAGE}:id/progress_indicator    visible
    Return From Keyword If    ${is_searching}    ${TRUE}

    ${text_changed}=    Run Keyword And Return Status    Wait Until Keyword Succeeds    10s    1s    Instruction Text Should Be Gone
    Return From Keyword If    ${text_changed}    ${TRUE}

    Fail    App UI did not move out of the initial instruction state.

Instruction Text Should Be Gone
    # Succeeds if the container is gone OR if the text inside no longer says "Start by searching"
    ${is_visible}=    Run Keyword And Return Status    Expect Element    id=${APP_PACKAGE}:id/empty_state_container    visible
    IF    not ${is_visible}
        Return From Keyword    ${TRUE}
    END
    ${current_text}=    Get Text    id=${APP_PACKAGE}:id/no_books_found
    Should Not Contain    ${current_text}    Start by searching

Verify Results Are Displayed
    # Wait for the UI to definitely move away from the idle state
    Wait Until Keyword Succeeds    30s    2s    Search Transition Started
    # Wait for any active network fetching to complete
    Wait Until Page Does Not Contain Element    id=${APP_PACKAGE}:id/progress_indicator    timeout=40s

    # Final check: the instruction text must NOT be visible
    Wait Until Keyword Succeeds    10s    1s    Instruction Text Should Be Gone

    # Expect either results or a non-instruction message
    ${has_results}=    Run Keyword And Return Status    Wait Until Element Is Visible    id=${APP_PACKAGE}:id/book_thumbnail    timeout=15s

    IF    not ${has_results}
        ${error_msg}=    Get Text    id=${APP_PACKAGE}:id/no_books_found
        IF    "Start by searching" in """${error_msg}"""
            Fail    Initial instruction still visible after search finished.
        ELSE IF    "Error fetching data" in """${error_msg}"""
            Fail    Search failed due to API rate limiting or server error. App displayed: ${error_msg}
        ELSE
            Fail    No results found. App displayed: ${error_msg}
        END
    END

    Page Should Not Contain Element    id=${APP_PACKAGE}:id/no_books_found

Verify No Results Found
    # Wait for the UI to move out of idle state
    Wait Until Keyword Succeeds    30s    2s    Search Transition Started
    # Wait for search to finish
    Wait Until Page Does Not Contain Element    id=${APP_PACKAGE}:id/progress_indicator    timeout=30s

    # Confirm text is "No books found"
    ${actual_text}=    Get Text    id=${APP_PACKAGE}:id/no_books_found
    IF    "Error fetching data" in """${actual_text}"""
        Fail    Search failed due to API rate limiting or server error. App displayed: ${actual_text}
    END

    Should Contain    ${actual_text}    No books found
    Page Should Not Contain Element    id=${APP_PACKAGE}:id/book_thumbnail

Rotate Device
    [Arguments]    ${orientation}
    ${orientation_upper}=    Evaluate    "${orientation}".upper()
    IF    "${orientation_upper}" == "LANDSCAPE"
        Landscape
    ELSE IF    "${orientation_upper}" == "PORTRAIT"
        Portrait
    ELSE
        Fail    Unknown orientation: ${orientation}. Use LANDSCAPE or PORTRAIT.
    END
    # Small sleep after rotation to allow Appium/Android to stabilize the hierarchy
    Sleep    1s
