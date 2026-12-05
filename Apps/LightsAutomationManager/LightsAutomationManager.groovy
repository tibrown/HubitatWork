/**
 *  Lights Automation Manager
 *
 *  Copyright 2025 Tim Brown
 *
 *  Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 *  in compliance with the License. You may obtain a copy of the License at:
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software distributed under the License is distributed
 *  on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License
 *  for the specific language governing permissions and limitations under the License.
 *
 */

definition(
    name: "Lights Automation Manager",
    namespace: "timbrown",
    author: "Tim Brown",
    description: "Comprehensive lighting automation managing mode-based schedules, night mode lights, desk lighting, color strips, master controls, a mode-gated SpecialLights group, and two independently mode-controlled generic switch/outlet groups. Floods handle their own motion detection. v1.3.0",
    category: "Lighting",
    iconUrl: "",
    iconX2Url: "",
    iconX3Url: "",
    singleThreaded: true
)

preferences {
    page(name: "mainPage")
}

def mainPage() {
    dynamicPage(name: "mainPage", title: "Lights Automation Manager", install: true, uninstall: true) {
        section("<b>═══════════════════════════════════════</b>\n<b>DESK LIGHTING</b>\n<b>═══════════════════════════════════════</b>") {
            input "deskMotion", "capability.motionSensor", title: "Desk Motion Sensor", required: false
            input "deskButton", "capability.pushableButton", title: "Desk Button", required: false
            input "deskLight", "capability.switchLevel", title: "Desk Light (with CT/Color)", required: false
            paragraph ""
            input "deskBrightLevel", "number", title: "Desk Bright Level (0-100)", defaultValue: 100, range: "0..100", required: false
            input "deskDimLevel", "number", title: "Desk Dim Level (0-100)", defaultValue: 5, range: "0..100", required: false
            input "deskColorTemp", "number", title: "Desk Color Temperature (K)", defaultValue: 2700, range: "2000..6500", required: false
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>LIGHT STRIPS - DEVICES</b>\n<b>═══════════════════════════════════════</b>") {
            input "lightStrip", "capability.colorControl", title: "Main Light Strip", required: false
            input "lanStrip", "capability.colorControl", title: "LAN Strip", required: false
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>LIGHT STRIPS - MORNING SETTINGS</b>\n<b>═══════════════════════════════════════</b>") {
            input "lightStripMorningColor", "enum", title: "Light Strip Morning Color", options: ["Blue", "Soft White", "Yellow", "Green", "Red", "White", "Custom"], defaultValue: "Soft White", required: false
            input "lightStripMorningCustomColor", "color", title: "Light Strip Morning Custom Color (if Custom selected)", required: false
            input "lightStripMorningLevel", "number", title: "Light Strip Morning Brightness (0-100) - applies to all colors", defaultValue: 50, range: "0..100", required: false
            paragraph ""
            input "lanStripMorningColor", "enum", title: "LAN Strip Morning Color", options: ["Blue", "Soft White", "Yellow", "Green", "Red", "White", "Custom"], defaultValue: "Yellow", required: false
            input "lanStripMorningCustomColor", "color", title: "LAN Strip Morning Custom Color (if Custom selected)", required: false
            input "lanStripMorningLevel", "number", title: "LAN Strip Morning Brightness (0-100) - applies to all colors", defaultValue: 96, range: "0..100", required: false
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>MORNING COLOR SWITCHES</b>\n<b>═══════════════════════════════════════</b>") {
            input "morningColorSwitches", "capability.switch", title: "Morning Color Switches (when turned on, set strips to morning colors)", multiple: true, required: false
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>LIGHT STRIPS - EVENING SETTINGS</b>\n<b>═══════════════════════════════════════</b>") {
            input "lightStripEveningColor", "enum", title: "Light Strip Evening Color", options: ["Blue", "Soft White", "Yellow", "Green", "Red", "White", "Custom"], defaultValue: "Soft White", required: false
            input "lightStripEveningCustomColor", "color", title: "Light Strip Evening Custom Color (if Custom selected)", required: false
            input "lightStripEveningLevel", "number", title: "Light Strip Evening Brightness (0-100) - applies to all colors", defaultValue: 50, range: "0..100", required: false
            paragraph ""
            input "lanStripEveningColor", "enum", title: "LAN Strip Evening Color", options: ["Blue", "Soft White", "Yellow", "Green", "Red", "White", "Custom"], defaultValue: "Yellow", required: false
            input "lanStripEveningCustomColor", "color", title: "LAN Strip Evening Custom Color (if Custom selected)", required: false
            input "lanStripEveningLevel", "number", title: "LAN Strip Evening Brightness (0-100) - applies to all colors", defaultValue: 96, range: "0..100", required: false
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>EVENING COLOR SWITCHES</b>\n<b>═══════════════════════════════════════</b>") {
            input "eveningColorSwitches", "capability.switch", title: "Evening Color Switches (when turned on, set strips to evening colors)", multiple: true, required: false
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>LIGHT STRIPS - NIGHT SETTINGS</b>\n<b>═══════════════════════════════════════</b>") {
            input "lightStripNightColor", "enum", title: "Light Strip Night Color", options: ["Blue", "Soft White", "Yellow", "Green", "Red", "White", "Custom"], defaultValue: "Blue", required: false
            input "lightStripNightCustomColor", "color", title: "Light Strip Night Custom Color (if Custom selected)", required: false
            input "lightStripNightLevel", "number", title: "Light Strip Night Brightness (0-100) - applies to all colors", defaultValue: 30, range: "0..100", required: false
            paragraph ""
            input "lanStripNightColor", "enum", title: "LAN Strip Night Color", options: ["Blue", "Soft White", "Yellow", "Green", "Red", "White", "Custom"], defaultValue: "Blue", required: false
            input "lanStripNightCustomColor", "color", title: "LAN Strip Night Custom Color (if Custom selected)", required: false
            input "lanStripNightLevel", "number", title: "LAN Strip Night Brightness (0-100) - applies to all colors", defaultValue: 30, range: "0..100", required: false
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>NIGHT COLOR SWITCHES</b>\n<b>═══════════════════════════════════════</b>") {
            input "nightColorSwitches", "capability.switch", title: "Night Color Switches (when turned on, set strips to night colors)", multiple: true, required: false
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>NIGHT MODE LIGHTS</b>\n<b>═══════════════════════════════════════</b>") {
            input "nightModeLights", "capability.switch", title: "Night Mode Lights (turn ON during Night mode)", 
                description: "These lights turn ON during Night mode. Configure which modes turn them OFF below. Do not include these in Generic Switches.",
                multiple: true, required: false
            input "nightModeLightsOffModes", "enum", title: "Turn OFF Night Mode Lights when entering:",
                description: "Select which modes should turn OFF the Night Mode Lights. If none selected, lights remain ON across mode changes.",
                options: ["Morning", "Day", "Evening"], multiple: true, required: false
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>OFFICE LIGHTS</b>\n<b>═══════════════════════════════════════</b>") {
            input "officeLights", "capability.switch", title: "Office Lights",
                description: "Office lights controlled by mode. Configure which modes turn them ON and OFF below.",
                multiple: true, required: false
            input "officeLightsOnModes", "enum", title: "Turn ON Office Lights when entering:",
                description: "Select which modes should turn ON the Office Lights.",
                options: ["Morning", "Day", "Evening", "Night"], multiple: true, required: false
            input "officeLightsOffModes", "enum", title: "Turn OFF Office Lights when entering:",
                description: "Select which modes should turn OFF the Office Lights.",
                options: ["Morning", "Day", "Evening", "Night"], multiple: true, required: false
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>SPECIAL LIGHTS (SPECIALLIGHTS)</b>\n<b>═══════════════════════════════════════</b>") {
            input "specialLights", "capability.switch", title: "Special Lights (switches/lights in this group)",
                description: "This group is forced ON whenever the hub mode is one of the modes selected below, and forced OFF in every other mode.",
                multiple: true, required: false
            input "specialLightsOnModes", "enum", title: "Turn ON Special Lights when mode is:",
                description: "If no mode is selected, the group is always forced OFF.",
                options: ["Morning", "Day", "Evening", "Night", "Away"], multiple: true, required: false
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>GENERIC SWITCHES & OUTLETS — LIST 1</b>\n<b>═══════════════════════════════════════</b>") {
            input "genericSwitches", "capability.switch", title: "Generic Switches/Outlets — List 1 (mode-controlled)",
                description: "List 1 devices (existing selections carry over from the old single list). Do not also put these devices in List 2, Night Mode Lights, Office Lights, or Special Lights.",
                multiple: true, required: false
            input "genericSwitchesOnModes", "enum", title: "Turn ON List 1 when entering:",
                description: "Modes that turn List 1 ON. To match the old hardcoded behavior: Morning, Evening.",
                options: ["Morning", "Day", "Evening", "Night", "Away"], multiple: true, required: false
            input "genericSwitchesOffModes", "enum", title: "Turn OFF List 1 when entering:",
                description: "Modes that turn List 1 OFF. To match the old hardcoded behavior: Night, Day. A mode in neither list leaves List 1 unchanged (e.g. Away). If a mode is in both lists, ON wins.",
                options: ["Morning", "Day", "Evening", "Night", "Away"], multiple: true, required: false
        }

        section("<b>═══════════════════════════════════════</b>\n<b>GENERIC SWITCHES & OUTLETS — LIST 2</b>\n<b>═══════════════════════════════════════</b>") {
            input "genericSwitches2", "capability.switch", title: "Generic Switches/Outlets — List 2 (mode-controlled)",
                description: "List 2 devices, controlled independently by their own mode lists below. Do not also put these devices in List 1 or any other light group.",
                multiple: true, required: false
            input "genericSwitches2OnModes", "enum", title: "Turn ON List 2 when entering:",
                description: "Modes that turn List 2 ON.",
                options: ["Morning", "Day", "Evening", "Night", "Away"], multiple: true, required: false
            input "genericSwitches2OffModes", "enum", title: "Turn OFF List 2 when entering:",
                description: "Modes that turn List 2 OFF. A mode in neither list leaves List 2 unchanged. If a mode is in both lists, ON wins.",
                options: ["Morning", "Day", "Evening", "Night", "Away"], multiple: true, required: false
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>FLOOD LIGHTS</b>\n<b>═══════════════════════════════════════</b>") {
            input "floodLights", "capability.switch", title: "Flood Lights", multiple: true, required: false
            input "turnFloodsOn", "capability.switch", title: "Turn Floods On Switch (turns on all floods)", required: false
            paragraph "<small><i>Note: Flood lights handle their own motion detection internally - this app does not turn floods on for motion</i></small>"
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>MASTER LIGHT CONTROLS</b>\n<b>═══════════════════════════════════════</b>") {
            input "allLights", "capability.switch", title: "All Lights Group", multiple: true, required: false
            input "allLightsSwitch", "capability.switch", title: "All Lights Master Switch", required: false
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>CONDITION SWITCHES</b>\n<b>═══════════════════════════════════════</b>") {
            input "onPTO", "capability.switch", title: "On PTO Switch", required: false
            paragraph "<small><i>Note: PTO switch automatically turns ON at 11pm Friday and OFF at 11pm Sunday</i></small>"
            input "holiday", "capability.switch", title: "Holiday Switch", required: false
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>CROSS-APP COMMUNICATION</b>\n<b>═══════════════════════════════════════</b>") {
            input "emergencyLightTrigger", "capability.switch", title: "Emergency Light Trigger (receives from other apps)", required: false
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>MODE TIMING ADJUSTMENTS</b>\n<b>═══════════════════════════════════════</b>") {
            input "eveningModeAdvance", "number", title: "Evening Mode Advance (minutes)", description: "Turn on Evening lights this many minutes BEFORE mode changes to Evening", defaultValue: 0, range: "0..60", required: false
            input "sunsetHubVarName", "text", title: "Sunset Hub Variable Name", description: "Hub variable written by EnvironmentalControlManager containing today's sunset time (e.g. Sunset)", defaultValue: "Sunset", required: false
            input "dayModeDelay", "number", title: "Day Mode Delay (minutes)", description: "Wait time after mode becomes Day before adjusting lights", defaultValue: 0, range: "0..60", required: false
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>LOGGING</b>\n<b>═══════════════════════════════════════</b>") {
            input "logLevel", "enum", title: "Log Level", options: ["None","Info","Debug","Trace"], defaultValue: "Info"
        }
        
        section("<b>═══════════════════════════════════════</b>\n<b>ADVANCED SETTINGS</b>\n<b>═══════════════════════════════════════</b>") {
            paragraph "<i>Fine-tune device control timing to optimize reliability for your mesh network. Default values work for most setups.</i>"
            input "batchDelay", "number", title: "Batch Delay (milliseconds)", description: "Delay between each device command when controlling multiple devices (prevents mesh flooding)", defaultValue: 300, required: false
            input "verificationWait", "number", title: "Verification Wait (milliseconds)", description: "Time to wait after sending commands before verifying device states", defaultValue: 3000, required: false
            input "retryDelay", "number", title: "Retry Delay (milliseconds)", description: "Time to wait before retrying failed devices", defaultValue: 2000, required: false
            input "enableDiagnostics", "bool", title: "Enable Diagnostic Logging?", description: "Detailed logging to troubleshoot device control issues", defaultValue: false, required: false
        }
    }
}

def installed() {
    logInfo "Lights Automation Manager installed"
    initialize()
}

def updated() {
    logInfo "Lights Automation Manager updated"
    unsubscribe()
    unschedule()
    initialize()
    
    // Apply current mode lighting settings immediately when Done is clicked
    applyCurrentModeLighting()
}

def applyCurrentModeLighting() {
    String currentMode = location.mode
    logInfo "Applying lighting settings for current mode: ${currentMode}"
    
    switch(currentMode) {
        case "Night":
            handleNightMode()
            break
        case "Evening":
            executeEveningModeLighting()
            break
        case "Morning":
            handleMorningMode()
            break
        case "Day":
            // Day mode turns lights off, so don't reapply unless user wants that
            logDebug "Current mode is Day - not reapplying (lights would turn off)"
            break
        default:
            logDebug "No specific lighting to apply for mode: ${currentMode}"
    }
}

def initialize() {
    logInfo "Initializing Lights Automation Manager"
    
    // Mode changes
    subscribe(location, "mode", modeHandler)
    subscribe(location, "mode", officeLightsModeHandler)
    subscribe(location, "mode", specialLightsModeHandler)
    subscribe(location, "mode", genericSwitchesModeHandler)
    
    // Schedule Evening mode advance if configured
    scheduleEveningAdvance()
    if (settings.eveningModeAdvance > 0) {
        // Subscribe to sunsetTime so the advance reschedules itself daily when
        // Hubitat publishes the next day's solar times (fires every evening)
        subscribe(location, "sunsetTime", "scheduleEveningAdvanceFromEvent")
    }
    
    // Desk controls
    if (deskMotion) subscribe(deskMotion, "motion.active", deskMotionHandler)
    if (deskButton) {
        subscribe(deskButton, "pushed", deskButtonHandler)
        subscribe(deskButton, "doubleTapped", deskButtonHandler)
    }
    
    // Note: Flood motion sensors are NOT subscribed here because the flood lights
    // handle their own motion detection internally
    
    // Cross-app communication
    if (emergencyLightTrigger) subscribe(emergencyLightTrigger, "switch.on", handleEmergencyLightTrigger)
    
    // All lights master switch
    if (allLightsSwitch) subscribe(allLightsSwitch, "switch", allLightsSwitchHandler)
    
    // Turn floods on switch
    if (turnFloodsOn) subscribe(turnFloodsOn, "switch.on", turnFloodsOnHandler)
    
    // Color mode switches
    if (morningColorSwitches) subscribe(morningColorSwitches, "switch.on", morningColorSwitchHandler)
    if (eveningColorSwitches) subscribe(eveningColorSwitches, "switch.on", eveningColorSwitchHandler)
    if (nightColorSwitches) subscribe(nightColorSwitches, "switch.on", nightColorSwitchHandler)
    
    // Schedule PTO weekend automation (on at Friday 11pm, off at Sunday 11pm)
    if (onPTO) {
        schedule("0 0 23 ? * FRI", "turnOnPTOFridayNight")
        schedule("0 0 23 ? * SUN", "turnOffPTOSundayNight")
    }
    
    // Set office lights based on current mode
    officeLightsModeHandler(null)

    // Apply SpecialLights group based on current mode
    specialLightsModeHandler(null)

    // Apply generic switch lists based on current mode
    genericSwitchesModeHandler(null)
}

// ========================================
// MODE CHANGE HANDLER
// ========================================

def modeHandler(evt) {
    String mode = evt.value?.trim()
    logInfo "Mode changed to: ${mode}"
    
    switch(mode) {
        case "Night":
            handleNightMode()
            break
        case "Evening":
            handleEveningMode()
            break
        case "Morning":
            handleMorningMode()
            break
        case "Day":
            logInfo "DAY MODE DETECTED - Calling handleDayMode()"
            handleDayMode()
            break
        default:
            logInfo "No specific lighting automation for mode: ${mode} (check mode name spelling/case)"
    }
}

def handleNightMode() {
    // Prevent cascading calls within 10 seconds
    if (atomicState.lastNightMode && (now() - atomicState.lastNightMode) < 10000) {
        logDebug "Ignoring handleNightMode - already executed recently"
        return
    }
    atomicState.lastNightMode = now()
    
    logInfo "Executing Night mode lighting"
    def diagnostics = settings.enableDiagnostics != null ? settings.enableDiagnostics : false
    
    
    // Turn on night mode lights
    if (nightModeLights) {
        if (diagnostics) logDeviceStates(nightModeLights, "NightModeLights-Night")
        turnOnDevicesWithRetry(nightModeLights, "NightModeLights")
        logInfo "Turned on ${nightModeLights.size()} night mode light(s)"
    }
    
    // Set light strips with individual settings - with safe defaults
    def lightStripColorInfo = resolveColor("lightStripNightColor", "lightStripNightCustomColor", "Blue")
    Integer lightStripLevel = (settings.lightStripNightLevel ?: 30) as Integer
    def lanStripColorInfo = resolveColor("lanStripNightColor", "lanStripNightCustomColor", "Blue")
    Integer lanStripLevel = (settings.lanStripNightLevel ?: 30) as Integer
    
    logInfo "Night mode - Light strip: ${lightStripColorInfo.name}@${lightStripLevel}%, LAN strip: ${lanStripColorInfo.name}@${lanStripLevel}%"
    
    setStripWithColor(lightStrip, lightStripColorInfo, lightStripLevel)
    setStripWithColor(lanStrip, lanStripColorInfo, lanStripLevel)
    
    // Set desk light to dimmest
    setDeskLight(settings.deskDimLevel as Integer)
    
    // Turn off all flood lights for night mode (they will activate on motion detection)
    def floodLights = [
        floodRear,
        floodSide,
        floodShower,
        floodWoodshed,
        floodOffice,
        floodCarport
    ].findAll { it != null }
    
    if (floodLights) {
        if (diagnostics) logDeviceStates(floodLights, "Floods-Night")
        turnOffDevicesWithRetry(floodLights, "Floods")
        logInfo "Turned off ${floodLights.size()} flood light(s) for night mode (will activate on motion)"
    }
}

def handleEveningMode() {
    // Prevent cascading calls within 10 seconds
    if (atomicState.lastEveningMode && (now() - atomicState.lastEveningMode) < 10000) {
        logDebug "Ignoring handleEveningMode - already executed recently"
        return
    }
    atomicState.lastEveningMode = now()
    
    logInfo "Executing Evening mode lighting"
    
    // Cancel any pending advance execution (in case mode changed manually before scheduled time)
    unschedule("executeEveningModeLighting")
    
    executeEveningModeLighting()
}

def executeEveningModeLighting(Boolean fromAdvance = false) {
    logInfo "Executing Evening mode lighting adjustments"
    def diagnostics = settings.enableDiagnostics != null ? settings.enableDiagnostics : false
    
    // Turn off night mode lights if Evening is selected
    if (nightModeLights && nightModeLightsOffModes?.contains("Evening")) {
        if (diagnostics) logDeviceStates(nightModeLights, "NightModeLights-Evening")
        turnOffDevicesWithRetry(nightModeLights, "NightModeLights")
        logInfo "Turned off ${nightModeLights.size()} night mode light(s) for Evening mode"
    }
    
    // Generic switch lists: on a real Evening mode event genericSwitchesModeHandler
    // applies them. On the sunset advance there is no mode event yet, so apply
    // them here as-if Evening to preserve the Evening advance timing.
    if (fromAdvance) {
        logInfo "Evening advance: applying generic switch lists as-if Evening mode"
        applyGenericSwitchGroups("Evening")
    }
    
    // Set light strips with individual settings - with safe defaults
    def lightStripColorInfo = resolveColor("lightStripEveningColor", "lightStripEveningCustomColor", "Soft White")
    Integer lightStripLevel = (settings.lightStripEveningLevel ?: 50) as Integer
    def lanStripColorInfo = resolveColor("lanStripEveningColor", "lanStripEveningCustomColor", "Yellow")
    Integer lanStripLevel = (settings.lanStripEveningLevel ?: 96) as Integer
    
    logInfo "Evening mode - Light strip: ${lightStripColorInfo.name}@${lightStripLevel}%, LAN strip: ${lanStripColorInfo.name}@${lanStripLevel}%"
    
    setStripWithColor(lightStrip, lightStripColorInfo, lightStripLevel)
    setStripWithColor(lanStrip, lanStripColorInfo, lanStripLevel)
    
    // Turn on all flood lights for evening security
    def floodLights = [
        floodRear,
        floodSide,
        floodShower,
        floodWoodshed,
        floodOffice,
        floodCarport
    ].findAll { it != null }
    
    if (floodLights) {
        if (diagnostics) logDeviceStates(floodLights, "Floods-Evening")
        // Turn on floods - if they support level, set to 100%
        floodLights.each { flood ->
            if (flood.hasCapability("SwitchLevel")) {
                flood.setLevel(100)
            } else {
                flood.on()
            }
        }
        logInfo "Turned on ${floodLights.size()} flood light(s) for evening mode"
    }
}

def handleMorningMode() {
    // Prevent cascading calls within 10 seconds
    if (atomicState.lastMorningMode && (now() - atomicState.lastMorningMode) < 10000) {
        logDebug "Ignoring handleMorningMode - already executed recently"
        return
    }
    atomicState.lastMorningMode = now()
    
    logInfo "Executing Morning mode lighting"
    def diagnostics = settings.enableDiagnostics != null ? settings.enableDiagnostics : false
    
    // Turn on all flood lights for morning mode
    def floodLights = [
        floodRear,
        floodSide,
        floodShower,
        floodWoodshed,
        floodOffice,
        floodCarport
    ].findAll { it != null }
    
    // Turn off night mode lights if Morning is selected
    if (nightModeLights && nightModeLightsOffModes?.contains("Morning")) {
        if (diagnostics) logDeviceStates(nightModeLights, "NightModeLights-Morning")
        turnOffDevicesWithRetry(nightModeLights, "NightModeLights")
        logInfo "Turned off ${nightModeLights.size()} night mode light(s) for Morning mode"
    }
    
    if (floodLights) {
        if (diagnostics) logDeviceStates(floodLights, "Floods-Morning")
        // Turn on floods - if they support level, set to 100%
        floodLights.each { flood ->
            if (flood.hasCapability("SwitchLevel")) {
                flood.setLevel(100)
            } else {
                flood.on()
            }
        }
        logInfo "Turned on ${floodLights.size()} flood light(s) for morning mode"
    }
    
    // Check conditions
    Boolean holidayOn = holiday && holiday.currentValue("switch") == "on"
    Boolean ptoOn = onPTO && onPTO.currentValue("switch") == "on"
    
    if (!holidayOn && !ptoOn) {
        logDebug "Morning conditions met (not holiday, not PTO) - turning on lights"
        
        
        // Set light strips with individual settings - with safe defaults
        def lightStripColorInfo = resolveColor("lightStripMorningColor", "lightStripMorningCustomColor", "Soft White")
        Integer lightStripLevel = (settings.lightStripMorningLevel ?: 50) as Integer
        def lanStripColorInfo = resolveColor("lanStripMorningColor", "lanStripMorningCustomColor", "Yellow")
        Integer lanStripLevel = (settings.lanStripMorningLevel ?: 96) as Integer
        
        logInfo "Morning mode - Light strip: ${lightStripColorInfo.name}@${lightStripLevel}%, LAN strip: ${lanStripColorInfo.name}@${lanStripLevel}%"
        
        setStripWithColor(lightStrip, lightStripColorInfo, lightStripLevel)
        setStripWithColor(lanStrip, lanStripColorInfo, lanStripLevel)
    } else {
        logInfo "Morning lights skipped (Holiday: ${holidayOn}, PTO: ${ptoOn})"
        
        // Still update light strip per mode - with safe defaults
        def lightStripColorInfo = resolveColor("lightStripMorningColor", "lightStripMorningCustomColor", "Soft White")
        Integer lightStripLevel = (settings.lightStripMorningLevel ?: 50) as Integer
        
        logInfo "Morning mode (holiday/PTO) - Light strip only: ${lightStripColorInfo.name}@${lightStripLevel}%"
        
        setStripWithColor(lightStrip, lightStripColorInfo, lightStripLevel)
    }
}

def handleDayMode() {
    // Prevent cascading calls within 10 seconds
    if (atomicState.lastDayMode && (now() - atomicState.lastDayMode) < 10000) {
        logInfo "*** IGNORING handleDayMode - already executed recently (within 10 seconds) ***"
        return
    }
    atomicState.lastDayMode = now()
    
    logInfo "Executing Day mode lighting handler"
    
    // Check if delay is configured
    Integer delayMinutes = settings.dayModeDelay ?: 0
    
    if (delayMinutes > 0) {
        logInfo "*** Day mode: DELAYING light adjustments by ${delayMinutes} minute(s) - floods will turn off LATER ***"
        runIn(delayMinutes * 60, executeDayModeLighting)
    } else {
        logInfo "*** Day mode: NO DELAY - turning off floods IMMEDIATELY ***"
        executeDayModeLighting()
    }
}

def executeDayModeLighting() {
    logInfo "*** EXECUTING DAY MODE LIGHTING ADJUSTMENTS ***"
    def diagnostics = settings.enableDiagnostics != null ? settings.enableDiagnostics : false
    
    // Turn off night mode lights if Day is selected
    if (nightModeLights && nightModeLightsOffModes?.contains("Day")) {
        if (diagnostics) logDeviceStates(nightModeLights, "NightModeLights-Day")
        turnOffDevicesWithRetry(nightModeLights, "NightModeLights")
        logInfo "Turned off ${nightModeLights.size()} night mode light(s) for Day mode"
    }
    
    // Generic switch lists: applied here rather than in genericSwitchesModeHandler
    // so Day mode uses the configured dayModeDelay timing (see handleDayMode).
    applyGenericSwitchGroups("Day")
    
    // Turn off light strips
    if (lightStrip || lanStrip) {
        def strips = [lightStrip, lanStrip].findAll { it != null }
        if (diagnostics) logDeviceStates(strips, "LightStrips-Day")
        turnOffDevicesWithRetry(strips, "LightStrips")
    }
    
    // Turn off all flood lights during day
    def floodLights = [
        floodRear,
        floodSide,
        floodShower,
        floodWoodshed,
        floodOffice,
        floodCarport
    ].findAll { it != null }
    
    logInfo "Day mode flood check: Found ${floodLights.size()} flood lights to turn off"
    
    if (floodLights) {
        if (diagnostics) logDeviceStates(floodLights, "Floods-Day")
        logInfo "Turning off floods: ${floodLights.collect { it.displayName }.join(', ')}"
        turnOffDevicesWithRetry(floodLights, "Floods")
        logInfo "*** Turned off ${floodLights.size()} flood light(s) for day mode ***"
    } else {
        logInfo "No flood lights configured to turn off"
    }
}

// ========================================
// OFFICE LIGHTS HANDLER
// ========================================

def officeLightsModeHandler(evt) {
    if (!officeLights) {
        logDebug "No office lights configured"
        return
    }
    
    String currentMode = evt ? evt.value : location.mode
    logDebug "Office lights mode handler: current mode = ${currentMode}"
    
    // Check if current mode should turn lights ON
    if (officeLightsOnModes && officeLightsOnModes.contains(currentMode)) {
        logInfo "Turning ON office lights for ${currentMode} mode"
        turnOnDevicesWithRetry(officeLights, "Office Lights")
    }
    // Check if current mode should turn lights OFF
    else if (officeLightsOffModes && officeLightsOffModes.contains(currentMode)) {
        logInfo "Turning OFF office lights for ${currentMode} mode"
        turnOffDevicesWithRetry(officeLights, "Office Lights")
    }
    else {
        logDebug "No office lights action for ${currentMode} mode"
    }
}

// ========================================
// SPECIAL LIGHTS (SPECIALLIGHTS) HANDLER
// ========================================

def specialLightsModeHandler(evt) {
    if (!specialLights) {
        logDebug "No special lights configured"
        return
    }

    String currentMode = evt ? evt.value : location.mode
    logDebug "SpecialLights handler: current mode = ${currentMode}"

    boolean shouldBeOn = specialLightsOnModes?.contains(currentMode) ?: false

    if (shouldBeOn) {
        logInfo "Turning ON SpecialLights for ${currentMode} mode"
        turnOnDevicesWithRetry(specialLights, "SpecialLights")
    } else {
        logInfo "Turning OFF SpecialLights (mode ${currentMode} not in ON list ${specialLightsOnModes})"
        turnOffDevicesWithRetry(specialLights, "SpecialLights")
    }
}

// ========================================
// GENERIC SWITCHES (LIST 1 & LIST 2) HANDLER
// ========================================

def genericSwitchesModeHandler(evt) {
    String currentMode = evt ? evt.value : location.mode

    // Day is applied in executeDayModeLighting() instead, so the configured
    // dayModeDelay (handleDayMode) is preserved for the generic lists too.
    if (currentMode == "Day") {
        logDebug "Generic switches handler: Day deferred to executeDayModeLighting (preserves dayModeDelay)"
        return
    }

    logDebug "Generic switches handler: current mode = ${currentMode}"
    applyGenericSwitchGroups(currentMode)
}

def applyGenericSwitchGroups(String currentMode) {
    applyGenericSwitchGroup(genericSwitches, genericSwitchesOnModes, genericSwitchesOffModes, "GenericSwitches1", currentMode)
    applyGenericSwitchGroup(genericSwitches2, genericSwitches2OnModes, genericSwitches2OffModes, "GenericSwitches2", currentMode)
}

def applyGenericSwitchGroup(devices, onModes, offModes, String label, String currentMode) {
    if (!devices) {
        logDebug "No ${label} configured"
        return
    }

    def diagnostics = settings.enableDiagnostics != null ? settings.enableDiagnostics : false

    // Exclude light strips to avoid conflicts (same exclusion as the old hardcoded blocks)
    def switchesToControl = (devices instanceof List ? devices : [devices]).findAll { it.id != lightStrip?.id && it.id != lanStrip?.id }

    if (onModes?.contains(currentMode)) {
        // Preserve the old Morning behavior: generics do not turn on in Morning on Holiday/PTO
        if (currentMode == "Morning") {
            Boolean holidayOn = holiday && holiday.currentValue("switch") == "on"
            Boolean ptoOn = onPTO && onPTO.currentValue("switch") == "on"
            if (holidayOn || ptoOn) {
                logInfo "${label}: Morning ON skipped (Holiday: ${holidayOn}, PTO: ${ptoOn})"
                return
            }
        }
        if (diagnostics) logDeviceStates(switchesToControl, "${label}-${currentMode}")
        turnOnDevicesWithRetry(switchesToControl, label)
        logInfo "Turned ON ${switchesToControl.size()} ${label} device(s) for ${currentMode} mode"
    } else if (offModes?.contains(currentMode)) {
        if (diagnostics) logDeviceStates(switchesToControl, "${label}-${currentMode}")
        turnOffDevicesWithRetry(switchesToControl, label)
        logInfo "Turned OFF ${switchesToControl.size()} ${label} device(s) for ${currentMode} mode"
    } else {
        logDebug "${label}: no action for ${currentMode} mode (mode in neither ON nor OFF list)"
    }
}


// ========================================
// DESK LIGHTING HANDLERS
// ========================================

def deskMotionHandler(evt) {
    logDebug "Desk motion detected"
    Integer dimLevel = settings.deskDimLevel as Integer
    setDeskLight(dimLevel)
}

def deskButtonHandler(evt) {
    logInfo "Desk button event: ${evt.name} - ${evt.value}"
    
    // Only react to Button 1
    if (evt.value != "1") {
        logDebug "Ignoring button ${evt.value}"
        return
    }
    
    if (evt.name == "pushed") {
        // Single push = bright
        Integer brightLevel = settings.deskBrightLevel as Integer
        setDeskLight(brightLevel)
    } else if (evt.name == "doubleTapped") {
        // Double tap = dim
        Integer dimLevel = settings.deskDimLevel as Integer
        setDeskLight(dimLevel)
    }
}

def setDeskLight(Integer level = null) {
    if (!deskLight) {
        logDebug "No desk light configured"
        return
    }
    
    Integer finalLevel = level ?: (settings.deskDimLevel as Integer)
    Integer colorTemp = settings.deskColorTemp as Integer
    
    logDebug "Setting desk light to level ${finalLevel}, CT ${colorTemp}K"
    
    deskLight.setLevel(finalLevel)
    
    if (deskLight.hasCommand("setColorTemperature")) {
        deskLight.setColorTemperature(colorTemp)
    }
}

def setDeskLightRed() {
    if (!deskLight) {
        logDebug "No desk light configured"
        return
    }
    
    logInfo "Setting desk light to RED (emergency indicator)"
    
    if (deskLight.hasCommand("setColor")) {
        deskLight.setColor([hue: 0, saturation: 100, level: 100])
    } else if (deskLight.hasCommand("setLevel")) {
        deskLight.setLevel(100)
    } else {
        deskLight.on()
    }
}

// ========================================
// LIGHT STRIP HANDLERS
// ========================================

def setStrip(device, String colorName, Integer level) {
    if (!device) {
        logDebug "setStrip called with null device"
        return
    }
    
    // Validate inputs
    if (level == null) {
        logDebug "setStrip: level is null for ${device.displayName}, using default 50"
        level = 50
    }
    if (!colorName) {
        logDebug "setStrip: colorName is null for ${device.displayName}, using default White"
        colorName = "White"
    }
    
    logDebug "setStrip: ${device.displayName} -> ${colorName} @ ${level}%"
    
    if (level == 0) {
        device.off()
        return
    }
    
    // Always ensure device is on and ready before setting color
    // Some devices need a fresh on() command to properly accept color changes
    // even when already on (especially during mode transitions)
    logDebug "Ensuring ${device.displayName} is on and ready"
    device.on()
    pauseExecution(1000) // Wait for device to be ready
    
    // Set color first (which includes level), then confirm level
    // This prevents the setLevel call from being overwritten by setColor
    switch(colorName) {
        case "Blue":
            device.setColor([hue: 66, saturation: 100, level: level])
            break
        case "Soft White":
            if (device.hasCommand("setColorTemperature")) {
                device.setLevel(level)
                pauseExecution(300)
                device.setColorTemperature(2700)
            } else {
                device.setColor([hue: 23, saturation: 56, level: level])
            }
            break
        case "Yellow":
            device.setColor([hue: 18, saturation: 19, level: level])
            break
        case "Green":
            device.setColor([hue: 33, saturation: 100, level: level])
            break
        case "Red":
            device.setColor([hue: 0, saturation: 100, level: level])
            break
        case "White":
            if (device.hasCommand("setColorTemperature")) {
                device.setLevel(level)
                pauseExecution(300)
                device.setColorTemperature(5000)
            } else {
                device.setColor([hue: 0, saturation: 0, level: level])
            }
            break
        default:
            logDebug "Unknown color: ${colorName}, defaulting to White"
            if (device.hasCommand("setColorTemperature")) {
                device.setLevel(level)
                pauseExecution(300)
                device.setColorTemperature(5000)
            } else {
                device.setColor([hue: 0, saturation: 0, level: level])
            }
    }
    
    // Small delay to allow command to process
    pauseExecution(300)
    
    // Verify and log the final state
    logDebug "Strip ${device.displayName} final state - Switch: ${device.currentValue('switch')}, Level: ${device.currentValue('level')}"
}

def setStripColor(String color) {
    logInfo "Setting light strips to ${color}"
    setStrip(lightStrip, color, 50)
    setStrip(lanStrip, color, 50)
}

// ========================================
// FLOOD LIGHT HANDLERS
// ========================================

// Note: Flood motion handlers have been removed because the flood lights
// handle their own motion detection internally. The app no longer turns
// floods on due to motion - the floods do that themselves.

def turnFloodsOnHandler(evt) {
    logInfo "Turn Floods On switch activated - turning on all flood lights at 100% brightness"
    def diagnostics = settings.enableDiagnostics != null ? settings.enableDiagnostics : false
    
    def floods = settings.floodLights ?: []
    
    if (floods.isEmpty()) {
        logDebug "No flood lights configured"
    } else {
        if (diagnostics) logDeviceStates(floods, "AllFloods")
        
        // Turn on floods at 100% brightness
        floods.each { flood ->
            if (flood.hasCommand("setLevel")) {
                flood.setLevel(100)
                logDebug "Set ${flood.displayName} to 100% brightness"
            } else {
                flood.on()
                logDebug "Turned on ${flood.displayName} (no level control)"
            }
        }
        
        logInfo "Turned on ${floods.size()} flood light(s) at 100% brightness"
    }
    
    // Reset the switch after a short delay
    runIn(2, resetTurnFloodsOnSwitch)
}

def resetTurnFloodsOnSwitch() {
    turnFloodsOn?.off()
    logDebug "Reset Turn Floods On switch"
}

// ========================================
// MASTER LIGHT CONTROLS
// ========================================

def allLightsSwitchHandler(evt) {
    logInfo "All lights master switch: ${evt.value}"
    
    if (evt.value == "on") {
        allLightsOn()
    } else {
        allLightsOff()
    }
}

def allLightsOn() {
    logInfo "Turning on all lights"
    def diagnostics = settings.enableDiagnostics != null ? settings.enableDiagnostics : false
    
    if (allLights) {
        def floodIds = (settings.floodLights ?: []).collect { it.id }
        def lightsToControl = allLights.findAll { 
            it.id != lightStrip?.id && 
            it.id != lanStrip?.id && 
            !floodIds.contains(it.id)
        }
        if (diagnostics) logDeviceStates(lightsToControl, "AllLights")
        turnOnDevicesWithRetry(lightsToControl, "AllLights")
        logDebug "Turned on ${lightsToControl.size()} lights (excluded strips and floods for separate control)"
    }
    
    // Turn on strips (they'll use their last color/level settings)
    def strips = [lightStrip, lanStrip].findAll { it != null }
    if (strips) {
        if (diagnostics) logDeviceStates(strips, "LightStrips")
        turnOnDevicesWithRetry(strips, "LightStrips")
    }
    
    // Desk light
    Integer brightLevel = settings.deskBrightLevel as Integer
    setDeskLight(brightLevel)
}

def allLightsOff() {
    logInfo "Turning off all lights"
    def diagnostics = settings.enableDiagnostics != null ? settings.enableDiagnostics : false
    
    if (allLights) {
        def floodIds = (settings.floodLights ?: []).collect { it.id }
        def lightsToControl = allLights.findAll { 
            it.id != lightStrip?.id && 
            it.id != lanStrip?.id && 
            !floodIds.contains(it.id)
        }
        if (diagnostics) logDeviceStates(lightsToControl, "AllLights")
        turnOffDevicesWithRetry(lightsToControl, "AllLights")
        logDebug "Turned off ${lightsToControl.size()} lights (excluded strips and floods for separate control)"
    }
    
    // Turn off strips and desk
    def devicesToOff = [lightStrip, lanStrip, deskLight].findAll { it != null }
    if (devicesToOff) {
        if (diagnostics) logDeviceStates(devicesToOff, "StripsAndDesk")
        turnOffDevicesWithRetry(devicesToOff, "StripsAndDesk")
    }
}

// ========================================
// CROSS-APP COMMUNICATION
// ========================================

def handleEmergencyLightTrigger(evt) {
    logInfo "Emergency light trigger received"
    
    // Turn on all lights for emergency
    allLightsOn()
    
    // Set strips to red
    setStrip(lightStrip, "Red", 100)
    setStrip(lanStrip, "Red", 100)
    
    // Auto-reset trigger
    runIn(2, resetEmergencyTrigger)
}

def resetEmergencyTrigger() {
    emergencyLightTrigger?.off()
}

// ========================================
// PTO WEEKEND SCHEDULING
// ========================================

def turnOnPTOFridayNight() {
    logInfo "Friday 11pm - turning ON PTO switch"
    onPTO?.on()
}

def turnOffPTOSundayNight() {
    logInfo "Sunday 11pm - turning OFF PTO switch"
    onPTO?.off()
}

// ========================================
// EVENING MODE ADVANCE SCHEDULING
// ========================================

def scheduleEveningAdvanceFromEvent(evt) {
    logDebug "sunsetTime event received - rescheduling Evening advance for tomorrow"
    scheduleEveningAdvance()
}

def scheduleEveningAdvance() {
    Integer advanceMinutes = settings.eveningModeAdvance ?: 0
    
    if (advanceMinutes <= 0) {
        logDebug "Evening mode advance disabled (${advanceMinutes} minutes)"
        return
    }
    
    // Try to read sunset from hub variable written by EnvironmentalControlManager.
    // The hub var is a String in "h:mm a" format (e.g. "7:45 PM"); timeToday() turns it
    // into a Date for today at that time. Fall back to location.sunset if unavailable.
    Date sunsetTime = null
    String varName = settings.sunsetHubVarName ?: "Sunset"
    try {
        def sunsetStr = getGlobalVar(varName)?.value
        if (sunsetStr) {
            sunsetTime = timeToday(sunsetStr, location.timeZone)
            logDebug "Evening advance: using ${varName} hub variable sunset = ${sunsetStr}"
        }
    } catch (e) {
        logDebug "Evening advance: hub variable '${varName}' not available (${e.message})"
    }
    
    if (!sunsetTime) {
        sunsetTime = location.sunset
        logDebug "Evening advance: falling back to location.sunset"
    }
    
    if (!sunsetTime) {
        logDebug "Evening advance: unable to determine sunset time - skipping"
        return
    }
    
    Date advanceTime = new Date(sunsetTime.time - (advanceMinutes * 60 * 1000))
    
    // Guard: if the advance time has already passed today, don't schedule it —
    // Hubitat silently ignores runOnce() with a past timestamp, causing the advance
    // to be skipped without any error.
    if (advanceTime <= new Date()) {
        logInfo "Evening advance: calculated time ${advanceTime.format('HH:mm', location.timeZone)} has already passed today - skipping until tomorrow"
        return
    }
    
    logInfo "Scheduling Evening lights to turn on at ${advanceTime.format('HH:mm', location.timeZone)} (${advanceMinutes} min before sunset)"
    runOnce(advanceTime, "checkAndExecuteEveningAdvance")
}

def checkAndExecuteEveningAdvance() {
    String currentMode = location.mode
    
    logDebug "Evening advance trigger - Current mode: ${currentMode}"
    
    // Only execute if we're not already in Evening or Night mode
    if (currentMode != "Evening" && currentMode != "Night") {
        logInfo "Executing Evening lights in advance of mode change"
        executeEveningModeLighting(true)
    } else {
        logDebug "Skipping Evening advance - already in ${currentMode} mode"
    }
    
    // Reschedule for tomorrow as a fallback (primary rescheduling is via sunsetTime subscription)
    runIn(300, "scheduleEveningAdvance")
}

// ========================================
// HELPER METHODS
// ========================================

// Helper method to log device states for diagnostics
def logDeviceStates(devices, deviceType) {
    if (!devices) return
    def diagnostics = settings.enableDiagnostics != null ? settings.enableDiagnostics : false
    if (!diagnostics) return
    
    def deviceList = devices instanceof List ? devices : [devices]
    deviceList.each { device ->
        def state = device.currentValue("switch")
        logDebug "${deviceType} - ${device.displayName}: ${state}"
    }
}

// Helper method to turn off devices with verification and retry
def turnOffDevicesWithRetry(devices, deviceType, retryCount = 0) {
    if (!devices) return
    
    def batchDelayMs = settings.batchDelay != null ? settings.batchDelay : 300
    def verificationWaitMs = settings.verificationWait != null ? settings.verificationWait : 3000
    def retryDelayMs = settings.retryDelay != null ? settings.retryDelay : 2000
    def diagnostics = settings.enableDiagnostics != null ? settings.enableDiagnostics : false
    
    if (diagnostics) logDebug "turnOffDevicesWithRetry called for ${deviceType}, attempt ${retryCount + 1}"
    
    def deviceList = devices instanceof List ? devices : [devices]
    def failedDevices = []
    
    // Send off commands in batches to prevent mesh flooding
    deviceList.eachWithIndex { device, index ->
        if (diagnostics) logDebug "Turning off ${deviceType}: ${device.displayName}"
        device.off()
        // Small delay between each device to prevent mesh congestion
        if (index < deviceList.size() - 1 && deviceList.size() > 3) {
            pauseExecution(batchDelayMs)
        }
    }
    
    // Wait for commands to process
    pauseExecution(verificationWaitMs)
    
    // Verify all devices turned off
    deviceList.each { device ->
        def currentState = device.currentValue("switch")
        if (currentState != "off") {
            logInfo "WARNING: ${deviceType} ${device.displayName} failed to turn off (state: ${currentState})"
            failedDevices.add(device)
        } else {
            if (diagnostics) logDebug "${deviceType} ${device.displayName} confirmed OFF"
        }
    }
    
    // Retry failed devices once
    if (failedDevices.size() > 0 && retryCount < 1) {
        logInfo "Retrying ${failedDevices.size()} failed ${deviceType} devices"
        pauseExecution(retryDelayMs)
        turnOffDevicesWithRetry(failedDevices, deviceType, retryCount + 1)
    } else if (failedDevices.size() > 0) {
        logInfo "ERROR: ${deviceType} devices still on after retry: ${failedDevices*.displayName.join(', ')}"
    }
}

// Helper method to turn on devices with verification and retry
def turnOnDevicesWithRetry(devices, deviceType, retryCount = 0) {
    if (!devices) return
    
    def batchDelayMs = settings.batchDelay != null ? settings.batchDelay : 300
    def verificationWaitMs = settings.verificationWait != null ? settings.verificationWait : 3000
    def retryDelayMs = settings.retryDelay != null ? settings.retryDelay : 2000
    def diagnostics = settings.enableDiagnostics != null ? settings.enableDiagnostics : false
    
    if (diagnostics) logDebug "turnOnDevicesWithRetry called for ${deviceType}, attempt ${retryCount + 1}"
    
    def deviceList = devices instanceof List ? devices : [devices]
    def failedDevices = []
    
    // Send on commands in batches to prevent mesh flooding
    deviceList.eachWithIndex { device, index ->
        if (diagnostics) logDebug "Turning on ${deviceType}: ${device.displayName}"
        device.on()
        // Small delay between each device to prevent mesh congestion
        if (index < deviceList.size() - 1 && deviceList.size() > 3) {
            pauseExecution(batchDelayMs)
        }
    }
    
    // Wait for commands to process
    pauseExecution(verificationWaitMs)
    
    // Verify all devices turned on
    deviceList.each { device ->
        def currentState = device.currentValue("switch")
        if (currentState != "on") {
            logInfo "WARNING: ${deviceType} ${device.displayName} failed to turn on (state: ${currentState})"
            failedDevices.add(device)
        } else {
            if (diagnostics) logDebug "${deviceType} ${device.displayName} confirmed ON"
        }
    }
    
    // Retry failed devices once
    if (failedDevices.size() > 0 && retryCount < 1) {
        logInfo "Retrying ${failedDevices.size()} failed ${deviceType} devices"
        pauseExecution(retryDelayMs)
        turnOnDevicesWithRetry(failedDevices, deviceType, retryCount + 1)
    } else if (failedDevices.size() > 0) {
        logInfo "ERROR: ${deviceType} devices still off after retry: ${failedDevices*.displayName.join(', ')}"
    }
}

// ========================================
// COLOR SWITCH HANDLERS
// ========================================

def morningColorSwitchHandler(evt) {
    logInfo "Morning color switch activated: ${evt.device.displayName} - setting strips to morning colors"
    
    // Set light strips with morning settings
    def lightStripColorInfo = resolveColor("lightStripMorningColor", "lightStripMorningCustomColor", "Soft White")
    Integer lightStripLevel = (settings.lightStripMorningLevel ?: 50) as Integer
    def lanStripColorInfo = resolveColor("lanStripMorningColor", "lanStripMorningCustomColor", "Yellow")
    Integer lanStripLevel = (settings.lanStripMorningLevel ?: 96) as Integer
    
    logInfo "Setting strips to morning colors - Light strip: ${lightStripColorInfo.name}@${lightStripLevel}%, LAN strip: ${lanStripColorInfo.name}@${lanStripLevel}%"
    
    setStripWithColor(lightStrip, lightStripColorInfo, lightStripLevel)
    setStripWithColor(lanStrip, lanStripColorInfo, lanStripLevel)
    
    // Reset the switches after a short delay
    runIn(2, resetMorningColorSwitches)
}

def eveningColorSwitchHandler(evt) {
    logInfo "Evening color switch activated: ${evt.device.displayName} - setting strips to evening colors"
    
    // Set light strips with evening settings
    def lightStripColorInfo = resolveColor("lightStripEveningColor", "lightStripEveningCustomColor", "Soft White")
    Integer lightStripLevel = (settings.lightStripEveningLevel ?: 50) as Integer
    def lanStripColorInfo = resolveColor("lanStripEveningColor", "lanStripEveningCustomColor", "Yellow")
    Integer lanStripLevel = (settings.lanStripEveningLevel ?: 96) as Integer
    
    logInfo "Setting strips to evening colors - Light strip: ${lightStripColorInfo.name}@${lightStripLevel}%, LAN strip: ${lanStripColorInfo.name}@${lanStripLevel}%"
    
    setStripWithColor(lightStrip, lightStripColorInfo, lightStripLevel)
    setStripWithColor(lanStrip, lanStripColorInfo, lanStripLevel)
    
    // Reset the switches after a short delay
    runIn(2, resetEveningColorSwitches)
}

def nightColorSwitchHandler(evt) {
    logInfo "Night color switch activated: ${evt.device.displayName} - setting strips to night colors"
    
    // Set light strips with night settings
    def lightStripColorInfo = resolveColor("lightStripNightColor", "lightStripNightCustomColor", "Blue")
    Integer lightStripLevel = (settings.lightStripNightLevel ?: 30) as Integer
    def lanStripColorInfo = resolveColor("lanStripNightColor", "lanStripNightCustomColor", "Blue")
    Integer lanStripLevel = (settings.lanStripNightLevel ?: 30) as Integer
    
    logInfo "Setting strips to night colors - Light strip: ${lightStripColorInfo.name}@${lightStripLevel}%, LAN strip: ${lanStripColorInfo.name}@${lanStripLevel}%"
    
    setStripWithColor(lightStrip, lightStripColorInfo, lightStripLevel)
    setStripWithColor(lanStrip, lanStripColorInfo, lanStripLevel)
    
    // Reset the switches after a short delay
    runIn(2, resetNightColorSwitches)
}

def resetMorningColorSwitches() {
    morningColorSwitches?.each { it.off() }
    logDebug "Reset morning color switches"
}

def resetEveningColorSwitches() {
    eveningColorSwitches?.each { it.off() }
    logDebug "Reset evening color switches"
}

def resetNightColorSwitches() {
    nightColorSwitches?.each { it.off() }
    logDebug "Reset night color switches"
}

// ========================================
// COLOR RESOLUTION
// ========================================

def resolveColor(String colorSettingName, String customColorSettingName, String defaultColor) {
    // Get the selected color option
    String selectedColor = settings[colorSettingName] ?: defaultColor
    
    if (selectedColor == "Custom") {
        // Use the custom color from color picker
        String customColorHex = settings[customColorSettingName]
        if (customColorHex) {
            def rgbMap = hexToRgb(customColorHex)
            def hsvMap = rgbToHsv(rgbMap.r, rgbMap.g, rgbMap.b)
            logDebug "Custom color: ${customColorHex} -> HSV(${hsvMap.hue}, ${hsvMap.saturation}, ${hsvMap.value})"
            return [
                name: "Custom (${customColorHex})",
                isCustom: true,
                hue: hsvMap.hue,
                saturation: hsvMap.saturation
            ]
        } else {
            logDebug "Custom color selected but no color picker value, using default: ${defaultColor}"
            return [name: defaultColor, isCustom: false]
        }
    } else {
        return [name: selectedColor, isCustom: false]
    }
}

def hexToRgb(String hex) {
    // Remove # if present
    hex = hex.replaceAll("#", "")
    
    def r = Integer.parseInt(hex.substring(0, 2), 16)
    def g = Integer.parseInt(hex.substring(2, 4), 16)
    def b = Integer.parseInt(hex.substring(4, 6), 16)
    
    return [r: r, g: g, b: b]
}

def rgbToHsv(int r, int g, int b) {
    def rf = r / 255.0
    def gf = g / 255.0
    def bf = b / 255.0
    
    def max = Math.max(rf, Math.max(gf, bf))
    def min = Math.min(rf, Math.min(gf, bf))
    def delta = max - min
    
    def h = 0
    def s = 0
    def v = max
    
    if (delta != 0) {
        s = delta / max
        
        if (rf == max) {
            h = ((gf - bf) / delta) % 6
        } else if (gf == max) {
            h = ((bf - rf) / delta) + 2
        } else {
            h = ((rf - gf) / delta) + 4
        }
        
        h = h * 60
        if (h < 0) h += 360
    }
    
    // Convert to Hubitat's 0-100 scale
    def hue = Math.round(h / 3.6) as Integer  // 0-100
    def saturation = Math.round(s * 100) as Integer  // 0-100
    
    return [hue: hue, saturation: saturation, value: v]
}

def setStripWithColor(device, colorInfo, Integer level) {
    if (!device) {
        logDebug "setStripWithColor called with null device"
        return
    }
    
    if (colorInfo.isCustom) {
        // Use custom HSV values
        setStripCustom(device, colorInfo.hue, colorInfo.saturation, level)
    } else {
        // Use preset color name
        setStrip(device, colorInfo.name, level)
    }
}

def setStripCustom(device, Integer hue, Integer saturation, Integer level) {
    if (!device) {
        logDebug "setStripCustom called with null device"
        return
    }
    
    // Validate inputs
    if (level == null) {
        logDebug "setStripCustom: level is null for ${device.displayName}, using default 50"
        level = 50
    }
    if (hue == null) hue = 0
    if (saturation == null) saturation = 100
    
    logDebug "setStripCustom: ${device.displayName} -> HSV(${hue}, ${saturation}) @ ${level}%"
    
    if (level == 0) {
        device.off()
        return
    }
    
    // Always ensure device is on and ready before setting color
    // Some devices need a fresh on() command to properly accept color changes
    // even when already on (especially during mode transitions)
    logDebug "Ensuring ${device.displayName} is on and ready"
    device.on()
    pauseExecution(1000) // Wait for device to be ready
    
    // Set custom color
    device.setColor([hue: hue, saturation: saturation, level: level])
    
    // Small delay to allow command to process
    pauseExecution(300)
    
    // Verify and log the final state
    logDebug "Strip ${device.displayName} final state - Switch: ${device.currentValue('switch')}, Level: ${device.currentValue('level')}"
}

def isSwitchOn(device) {
    return device && device.currentValue("switch") == "on"
}

// ========================================
// LOGGING
// ========================================

def logDebug(msg) {
    if (logLevel in ["Debug","Trace"]) log.debug "${app.label}: ${msg}"
}

def logInfo(msg) {
    if (logLevel in ["Info","Debug","Trace"]) log.info "${app.label}: ${msg}"
}
void logTrace(String msg) { if (logLevel == "Trace") log.trace "${app.label}: ${msg}" }
