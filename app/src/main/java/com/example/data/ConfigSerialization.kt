package com.example.data

import com.example.model.*
import com.google.firebase.firestore.DocumentSnapshot
import org.json.JSONArray
import org.json.JSONObject

object ConfigSerialization {

    fun toJson(config: InstituteConfig): String {
        val o = JSONObject()
        o.put("instituteName", config.instituteName)
        o.put("establishedYear", config.establishedYear)
        o.put("taglineHi", config.taglineHi)
        o.put("taglineEn", config.taglineEn)
        o.put("splashLogoUrl", config.splashLogoUrl)
        o.put("headerLogoUrl", config.headerLogoUrl)
        o.put("loginLogoUrl", config.loginLogoUrl)
        o.put("reportCardLogoUrl", config.reportCardLogoUrl)
        o.put("watermarkLogoUrl", config.watermarkLogoUrl)
        o.put("splashMessageHi", config.splashMessageHi)
        o.put("splashMessageEn", config.splashMessageEn)
        o.put("splashDurationMs", config.splashDurationMs)
        o.put("splashAnimation", config.splashAnimation)
        o.put("primaryColorHex", config.primaryColorHex)
        o.put("secondaryColorHex", config.secondaryColorHex)
        o.put("accentColorHex", config.accentColorHex)
        o.put("backgroundColorHex", config.backgroundColorHex)
        o.put("cardColorHex", config.cardColorHex)
        o.put("textColorHex", config.textColorHex)
        o.put("buttonColorHex", config.buttonColorHex)
        o.put("statusBarColorHex", config.statusBarColorHex)
        o.put("navBarColorHex", config.navBarColorHex)
        o.put("fontFamily", config.fontFamily)
        o.put("fontScaleMode", config.fontScaleMode)
        o.put("cornerRadiusDp", config.cornerRadiusDp)
        o.put("cardElevationDp", config.cardElevationDp)
        o.put("buttonStyle", config.buttonStyle)
        o.put("defaultThemeMode", config.defaultThemeMode)
        o.put("showThemeToggleToStudent", config.showThemeToggleToStudent)
        o.put("homeBgType", config.homeBgType)
        o.put("homeBgColor1Hex", config.homeBgColor1Hex)
        o.put("homeBgColor2Hex", config.homeBgColor2Hex)
        o.put("homeBgImageUrl", config.homeBgImageUrl)

        o.put("drawerEnabled", config.drawerEnabled)
        o.put("drawerItemsCsv", config.drawerItemsCsv)
        o.put("fabEnabled", config.fabEnabled)
        o.put("fabMode", config.fabMode)
        o.put("fabPosition", config.fabPosition)
        o.put("fabColorHex", config.fabColorHex)
        o.put("popupEnabled", config.popupEnabled)
        o.put("popupTitleHi", config.popupTitleHi)
        o.put("popupTitleEn", config.popupTitleEn)
        o.put("popupBodyHi", config.popupBodyHi)
        o.put("popupBodyEn", config.popupBodyEn)
        o.put("popupImageUrl", config.popupImageUrl)
        o.put("popupBtnTextHi", config.popupBtnTextHi)
        o.put("popupBtnTextEn", config.popupBtnTextEn)
        o.put("popupActionUrl", config.popupActionUrl)
        o.put("popupMaxShows", config.popupMaxShows)
        o.put("popupExpiresMillis", config.popupExpiresMillis)
        o.put("marqueeEnabled", config.marqueeEnabled)
        o.put("marqueeTextHi", config.marqueeTextHi)
        o.put("marqueeTextEn", config.marqueeTextEn)

        o.put("aboutHi", config.aboutHi)
        o.put("aboutEn", config.aboutEn)
        o.put("classesRangeText", config.classesRangeText)
        o.put("subjectsCsv", config.subjectsCsv)
        o.put("newBatchDate", config.newBatchDate)
        o.put("batch1Time", config.batch1Time)
        o.put("batch2Time", config.batch2Time)
        o.put("feeInfoHi", config.feeInfoHi)
        o.put("feeInfoEn", config.feeInfoEn)
        o.put("showContactForFeeOnly", config.showContactForFeeOnly)
        o.put("privacyPolicyHi", config.privacyPolicyHi)
        o.put("privacyPolicyEn", config.privacyPolicyEn)
        o.put("termsHi", config.termsHi)
        o.put("termsEn", config.termsEn)
        o.put("aboutAppHi", config.aboutAppHi)
        o.put("aboutAppEn", config.aboutAppEn)

        o.put("address", config.address)
        o.put("latitude", config.latitude)
        o.put("longitude", config.longitude)
        o.put("mapsUrl", config.mapsUrl)
        o.put("mapZoom", config.mapZoom)
        o.put("showDirectionsBtn", config.showDirectionsBtn)
        o.put("primaryPhone", config.primaryPhone)
        o.put("primaryName", config.primaryName)
        o.put("secondaryPhone", config.secondaryPhone)
        o.put("secondaryName", config.secondaryName)
        o.put("tertiaryPhone", config.tertiaryPhone)
        o.put("instituteEmail", config.instituteEmail)
        o.put("youtubeUrl", config.youtubeUrl)
        o.put("instagramUrl", config.instagramUrl)
        o.put("facebookUrl", config.facebookUrl)
        o.put("telegramUrl", config.telegramUrl)
        o.put("whatsappChannelUrl", config.whatsappChannelUrl)
        o.put("websiteUrl", config.websiteUrl)
        o.put("openingHoursHi", config.openingHoursHi)
        o.put("openingHoursEn", config.openingHoursEn)
        o.put("temporaryClosedNoticeHi", config.temporaryClosedNoticeHi)
        o.put("temporaryClosedNoticeEn", config.temporaryClosedNoticeEn)
        o.put("inquiryWhatsappPhone", config.inquiryWhatsappPhone)
        o.put("inquiryExtraFieldsCsv", config.inquiryExtraFieldsCsv)
        o.put("inquirySuccessHi", config.inquirySuccessHi)
        o.put("inquirySuccessEn", config.inquirySuccessEn)
        o.put("trustLineHi", config.trustLineHi)
        o.put("trustLineEn", config.trustLineEn)

        o.put("examTargetTitleHi", config.examTargetTitleHi)
        o.put("examTargetTitleEn", config.examTargetTitleEn)
        o.put("examDateMillis", config.examDateMillis)
        o.put("customBookCategoriesCsv", config.customBookCategoriesCsv)
        o.put("customClassesCsv", config.customClassesCsv)
        o.put("storageQuotaMb", config.storageQuotaMb)

        o.put("registrationFieldsCsv", config.registrationFieldsCsv)
        o.put("requireStudentApproval", config.requireStudentApproval)
        o.put("autoBirthdayWishEnabled", config.autoBirthdayWishEnabled)
        o.put("birthdayWishTemplateHi", config.birthdayWishTemplateHi)
        o.put("birthdayWishTemplateEn", config.birthdayWishTemplateEn)

        o.put("libraryEnabled", config.libraryEnabled)
        o.put("quizEnabled", config.quizEnabled)
        o.put("noticesEnabled", config.noticesEnabled)
        o.put("teachersEnabled", config.teachersEnabled)
        o.put("faqEnabled", config.faqEnabled)
        o.put("quotesEnabled", config.quotesEnabled)
        o.put("calculatorEnabled", config.calculatorEnabled)
        o.put("countdownEnabled", config.countdownEnabled)
        o.put("galleryEnabled", config.galleryEnabled)
        o.put("toppersEnabled", config.toppersEnabled)
        o.put("attendanceEnabled", config.attendanceEnabled)
        o.put("homeworkEnabled", config.homeworkEnabled)
        o.put("doubtsEnabled", config.doubtsEnabled)
        o.put("feesEnabled", config.feesEnabled)
        o.put("offlineDownloadEnabled", config.offlineDownloadEnabled)
        o.put("shareAppEnabled", config.shareAppEnabled)
        o.put("rateAppEnabled", config.rateAppEnabled)
        o.put("languageToggleEnabled", config.languageToggleEnabled)
        o.put("allowGuestMode", config.allowGuestMode)

        o.put("adminIdleTimeoutMinutes", config.adminIdleTimeoutMinutes)
        o.put("maxFailedAttempts", config.maxFailedAttempts)
        o.put("lockoutMinutes", config.lockoutMinutes)
        o.put("adminPinLockEnabled", config.adminPinLockEnabled)
        o.put("maxDevicesPerStudent", config.maxDevicesPerStudent)
        o.put("maintenanceMode", config.maintenanceMode)
        o.put("maintenanceMessageHi", config.maintenanceMessageHi)
        o.put("maintenanceMessageEn", config.maintenanceMessageEn)
        o.put("minAppVersionCode", config.minAppVersionCode)
        o.put("forceUpdateMessageHi", config.forceUpdateMessageHi)
        o.put("forceUpdateMessageEn", config.forceUpdateMessageEn)

        o.put("customLabels", JSONObject(config.customLabels))

        o.put("navTabs", JSONArray().apply {
            config.navTabs.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id); put("titleHi", t.titleHi); put("titleEn", t.titleEn)
                    put("iconName", t.iconName); put("enabled", t.enabled); put("orderIndex", t.orderIndex)
                })
            }
        })
        o.put("homeBlocks", JSONArray().apply {
            config.homeBlocks.forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id); put("titleHi", b.titleHi); put("titleEn", b.titleEn)
                    put("enabled", b.enabled); put("orderIndex", b.orderIndex)
                })
            }
        })
        o.put("bannerSlides", JSONArray().apply {
            config.bannerSlides.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id); put("titleHi", s.titleHi); put("titleEn", s.titleEn)
                    put("imageUrl", s.imageUrl); put("actionType", s.actionType); put("actionTarget", s.actionTarget)
                    put("startMillis", s.startMillis); put("endMillis", s.endMillis); put("enabled", s.enabled)
                })
            }
        })
        o.put("batches", JSONArray().apply {
            config.batches.forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id); put("nameHi", b.nameHi); put("nameEn", b.nameEn)
                    put("timing", b.timing); put("startDate", b.startDate); put("feeText", b.feeText)
                })
            }
        })
        o.put("feeTable", JSONArray().apply {
            config.feeTable.forEach { f ->
                put(JSONObject().apply {
                    put("id", f.id); put("className", f.className); put("courseName", f.courseName)
                    put("amount", f.amount); put("discountNote", f.discountNote)
                })
            }
        })
        o.put("holidays", JSONArray().apply {
            config.holidays.forEach { h ->
                put(JSONObject().apply {
                    put("id", h.id); put("dateLabel", h.dateLabel); put("titleHi", h.titleHi)
                    put("titleEn", h.titleEn); put("eventType", h.eventType)
                })
            }
        })
        o.put("faqs", JSONArray().apply {
            config.faqs.forEach { f ->
                put(JSONObject().apply {
                    put("id", f.id); put("questionHi", f.questionHi); put("questionEn", f.questionEn)
                    put("answerHi", f.answerHi); put("answerEn", f.answerEn); put("orderIndex", f.orderIndex)
                })
            }
        })
        o.put("testimonials", JSONArray().apply {
            config.testimonials.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id); put("studentName", t.studentName); put("batchYear", t.batchYear)
                    put("quoteHi", t.quoteHi); put("quoteEn", t.quoteEn)
                })
            }
        })
        o.put("customPages", JSONArray().apply {
            config.customPages.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id); put("titleHi", p.titleHi); put("titleEn", p.titleEn)
                    put("bodyHi", p.bodyHi); put("bodyEn", p.bodyEn); put("imageUrl", p.imageUrl)
                    put("buttonLabelHi", p.buttonLabelHi); put("buttonUrl", p.buttonUrl)
                    put("pdfUrl", p.pdfUrl); put("videoUrl", p.videoUrl)
                    put("showInMenu", p.showInMenu); put("showOnHome", p.showOnHome)
                })
            }
        })
        o.put("customButtons", JSONArray().apply {
            config.customButtons.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id); put("titleHi", c.titleHi); put("titleEn", c.titleEn)
                    put("subtitleHi", c.subtitleHi); put("subtitleEn", c.subtitleEn)
                    put("actionType", c.actionType); put("actionTarget", c.actionTarget); put("iconName", c.iconName)
                })
            }
        })
        o.put("contacts", JSONArray().apply {
            config.contacts.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id); put("name", c.name); put("role", c.role); put("phone", c.phone)
                    put("enableCall", c.enableCall); put("enableWhatsapp", c.enableWhatsapp)
                })
            }
        })
        return o.toString(2)
    }

    fun fromJson(raw: String, fallback: InstituteConfig = DefaultSeedData.defaultConfig): InstituteConfig {
        return try {
            val o = JSONObject(raw)
            val labelsMap = mutableMapOf<String, String>()
            val lblObj = o.optJSONObject("customLabels")
            if (lblObj != null) {
                lblObj.keys().forEach { k -> labelsMap[k] = lblObj.optString(k) }
            }

            fun <T> parseArr(key: String, def: List<T>, mapper: (JSONObject) -> T): List<T> {
                val arr = o.optJSONArray(key) ?: return def
                return (0 until arr.length()).mapNotNull { idx -> arr.optJSONObject(idx)?.let(mapper) }
            }

            fallback.copy(
                instituteName = o.optString("instituteName", fallback.instituteName),
                establishedYear = o.optString("establishedYear", fallback.establishedYear),
                taglineHi = o.optString("taglineHi", fallback.taglineHi),
                taglineEn = o.optString("taglineEn", fallback.taglineEn),
                splashLogoUrl = o.optString("splashLogoUrl", fallback.splashLogoUrl),
                headerLogoUrl = o.optString("headerLogoUrl", fallback.headerLogoUrl),
                loginLogoUrl = o.optString("loginLogoUrl", fallback.loginLogoUrl),
                reportCardLogoUrl = o.optString("reportCardLogoUrl", fallback.reportCardLogoUrl),
                watermarkLogoUrl = o.optString("watermarkLogoUrl", fallback.watermarkLogoUrl),
                splashMessageHi = o.optString("splashMessageHi", fallback.splashMessageHi),
                splashMessageEn = o.optString("splashMessageEn", fallback.splashMessageEn),
                splashDurationMs = o.optLong("splashDurationMs", fallback.splashDurationMs),
                splashAnimation = o.optString("splashAnimation", fallback.splashAnimation),
                primaryColorHex = o.optString("primaryColorHex", fallback.primaryColorHex),
                secondaryColorHex = o.optString("secondaryColorHex", fallback.secondaryColorHex),
                accentColorHex = o.optString("accentColorHex", fallback.accentColorHex),
                backgroundColorHex = o.optString("backgroundColorHex", fallback.backgroundColorHex),
                cardColorHex = o.optString("cardColorHex", fallback.cardColorHex),
                textColorHex = o.optString("textColorHex", fallback.textColorHex),
                buttonColorHex = o.optString("buttonColorHex", fallback.buttonColorHex),
                statusBarColorHex = o.optString("statusBarColorHex", fallback.statusBarColorHex),
                navBarColorHex = o.optString("navBarColorHex", fallback.navBarColorHex),
                fontFamily = o.optString("fontFamily", fallback.fontFamily),
                fontScaleMode = o.optString("fontScaleMode", fallback.fontScaleMode),
                cornerRadiusDp = o.optLong("cornerRadiusDp", fallback.cornerRadiusDp),
                cardElevationDp = o.optLong("cardElevationDp", fallback.cardElevationDp),
                buttonStyle = o.optString("buttonStyle", fallback.buttonStyle),
                defaultThemeMode = o.optString("defaultThemeMode", fallback.defaultThemeMode),
                showThemeToggleToStudent = o.optBoolean("showThemeToggleToStudent", fallback.showThemeToggleToStudent),
                homeBgType = o.optString("homeBgType", fallback.homeBgType),
                homeBgColor1Hex = o.optString("homeBgColor1Hex", fallback.homeBgColor1Hex),
                homeBgColor2Hex = o.optString("homeBgColor2Hex", fallback.homeBgColor2Hex),
                homeBgImageUrl = o.optString("homeBgImageUrl", fallback.homeBgImageUrl),
                drawerEnabled = o.optBoolean("drawerEnabled", fallback.drawerEnabled),
                drawerItemsCsv = o.optString("drawerItemsCsv", fallback.drawerItemsCsv),
                fabEnabled = o.optBoolean("fabEnabled", fallback.fabEnabled),
                fabMode = o.optString("fabMode", fallback.fabMode),
                fabPosition = o.optString("fabPosition", fallback.fabPosition),
                fabColorHex = o.optString("fabColorHex", fallback.fabColorHex),
                popupEnabled = o.optBoolean("popupEnabled", fallback.popupEnabled),
                popupTitleHi = o.optString("popupTitleHi", fallback.popupTitleHi),
                popupTitleEn = o.optString("popupTitleEn", fallback.popupTitleEn),
                popupBodyHi = o.optString("popupBodyHi", fallback.popupBodyHi),
                popupBodyEn = o.optString("popupBodyEn", fallback.popupBodyEn),
                popupImageUrl = o.optString("popupImageUrl", fallback.popupImageUrl),
                popupBtnTextHi = o.optString("popupBtnTextHi", fallback.popupBtnTextHi),
                popupBtnTextEn = o.optString("popupBtnTextEn", fallback.popupBtnTextEn),
                popupActionUrl = o.optString("popupActionUrl", fallback.popupActionUrl),
                popupMaxShows = o.optLong("popupMaxShows", fallback.popupMaxShows),
                popupExpiresMillis = o.optLong("popupExpiresMillis", fallback.popupExpiresMillis),
                marqueeEnabled = o.optBoolean("marqueeEnabled", fallback.marqueeEnabled),
                marqueeTextHi = o.optString("marqueeTextHi", fallback.marqueeTextHi),
                marqueeTextEn = o.optString("marqueeTextEn", fallback.marqueeTextEn),
                aboutHi = o.optString("aboutHi", fallback.aboutHi),
                aboutEn = o.optString("aboutEn", fallback.aboutEn),
                classesRangeText = o.optString("classesRangeText", fallback.classesRangeText),
                subjectsCsv = o.optString("subjectsCsv", fallback.subjectsCsv),
                newBatchDate = o.optString("newBatchDate", fallback.newBatchDate),
                batch1Time = o.optString("batch1Time", fallback.batch1Time),
                batch2Time = o.optString("batch2Time", fallback.batch2Time),
                feeInfoHi = o.optString("feeInfoHi", fallback.feeInfoHi),
                feeInfoEn = o.optString("feeInfoEn", fallback.feeInfoEn),
                showContactForFeeOnly = o.optBoolean("showContactForFeeOnly", fallback.showContactForFeeOnly),
                privacyPolicyHi = o.optString("privacyPolicyHi", fallback.privacyPolicyHi),
                privacyPolicyEn = o.optString("privacyPolicyEn", fallback.privacyPolicyEn),
                termsHi = o.optString("termsHi", fallback.termsHi),
                termsEn = o.optString("termsEn", fallback.termsEn),
                aboutAppHi = o.optString("aboutAppHi", fallback.aboutAppHi),
                aboutAppEn = o.optString("aboutAppEn", fallback.aboutAppEn),
                address = o.optString("address", fallback.address),
                latitude = o.optDouble("latitude", fallback.latitude),
                longitude = o.optDouble("longitude", fallback.longitude),
                mapsUrl = o.optString("mapsUrl", fallback.mapsUrl),
                mapZoom = o.optLong("mapZoom", fallback.mapZoom),
                showDirectionsBtn = o.optBoolean("showDirectionsBtn", fallback.showDirectionsBtn),
                primaryPhone = o.optString("primaryPhone", fallback.primaryPhone),
                primaryName = o.optString("primaryName", fallback.primaryName),
                secondaryPhone = o.optString("secondaryPhone", fallback.secondaryPhone),
                secondaryName = o.optString("secondaryName", fallback.secondaryName),
                tertiaryPhone = o.optString("tertiaryPhone", fallback.tertiaryPhone),
                instituteEmail = o.optString("instituteEmail", fallback.instituteEmail),
                youtubeUrl = o.optString("youtubeUrl", fallback.youtubeUrl),
                instagramUrl = o.optString("instagramUrl", fallback.instagramUrl),
                facebookUrl = o.optString("facebookUrl", fallback.facebookUrl),
                telegramUrl = o.optString("telegramUrl", fallback.telegramUrl),
                whatsappChannelUrl = o.optString("whatsappChannelUrl", fallback.whatsappChannelUrl),
                websiteUrl = o.optString("websiteUrl", fallback.websiteUrl),
                openingHoursHi = o.optString("openingHoursHi", fallback.openingHoursHi),
                openingHoursEn = o.optString("openingHoursEn", fallback.openingHoursEn),
                temporaryClosedNoticeHi = o.optString("temporaryClosedNoticeHi", fallback.temporaryClosedNoticeHi),
                temporaryClosedNoticeEn = o.optString("temporaryClosedNoticeEn", fallback.temporaryClosedNoticeEn),
                inquiryWhatsappPhone = o.optString("inquiryWhatsappPhone", fallback.inquiryWhatsappPhone),
                inquiryExtraFieldsCsv = o.optString("inquiryExtraFieldsCsv", fallback.inquiryExtraFieldsCsv),
                inquirySuccessHi = o.optString("inquirySuccessHi", fallback.inquirySuccessHi),
                inquirySuccessEn = o.optString("inquirySuccessEn", fallback.inquirySuccessEn),
                trustLineHi = o.optString("trustLineHi", fallback.trustLineHi),
                trustLineEn = o.optString("trustLineEn", fallback.trustLineEn),
                examTargetTitleHi = o.optString("examTargetTitleHi", fallback.examTargetTitleHi),
                examTargetTitleEn = o.optString("examTargetTitleEn", fallback.examTargetTitleEn),
                examDateMillis = o.optLong("examDateMillis", fallback.examDateMillis),
                customBookCategoriesCsv = o.optString("customBookCategoriesCsv", fallback.customBookCategoriesCsv),
                customClassesCsv = o.optString("customClassesCsv", fallback.customClassesCsv),
                storageQuotaMb = o.optLong("storageQuotaMb", fallback.storageQuotaMb),
                registrationFieldsCsv = o.optString("registrationFieldsCsv", fallback.registrationFieldsCsv),
                requireStudentApproval = o.optBoolean("requireStudentApproval", fallback.requireStudentApproval),
                autoBirthdayWishEnabled = o.optBoolean("autoBirthdayWishEnabled", fallback.autoBirthdayWishEnabled),
                birthdayWishTemplateHi = o.optString("birthdayWishTemplateHi", fallback.birthdayWishTemplateHi),
                birthdayWishTemplateEn = o.optString("birthdayWishTemplateEn", fallback.birthdayWishTemplateEn),
                libraryEnabled = o.optBoolean("libraryEnabled", fallback.libraryEnabled),
                quizEnabled = o.optBoolean("quizEnabled", fallback.quizEnabled),
                noticesEnabled = o.optBoolean("noticesEnabled", fallback.noticesEnabled),
                teachersEnabled = o.optBoolean("teachersEnabled", fallback.teachersEnabled),
                faqEnabled = o.optBoolean("faqEnabled", fallback.faqEnabled),
                quotesEnabled = o.optBoolean("quotesEnabled", fallback.quotesEnabled),
                calculatorEnabled = o.optBoolean("calculatorEnabled", fallback.calculatorEnabled),
                countdownEnabled = o.optBoolean("countdownEnabled", fallback.countdownEnabled),
                galleryEnabled = o.optBoolean("galleryEnabled", fallback.galleryEnabled),
                toppersEnabled = o.optBoolean("toppersEnabled", fallback.toppersEnabled),
                attendanceEnabled = o.optBoolean("attendanceEnabled", fallback.attendanceEnabled),
                homeworkEnabled = o.optBoolean("homeworkEnabled", fallback.homeworkEnabled),
                doubtsEnabled = o.optBoolean("doubtsEnabled", fallback.doubtsEnabled),
                feesEnabled = o.optBoolean("feesEnabled", fallback.feesEnabled),
                offlineDownloadEnabled = o.optBoolean("offlineDownloadEnabled", fallback.offlineDownloadEnabled),
                shareAppEnabled = o.optBoolean("shareAppEnabled", fallback.shareAppEnabled),
                rateAppEnabled = o.optBoolean("rateAppEnabled", fallback.rateAppEnabled),
                languageToggleEnabled = o.optBoolean("languageToggleEnabled", fallback.languageToggleEnabled),
                allowGuestMode = o.optBoolean("allowGuestMode", fallback.allowGuestMode),
                adminIdleTimeoutMinutes = o.optLong("adminIdleTimeoutMinutes", fallback.adminIdleTimeoutMinutes),
                maxFailedAttempts = o.optLong("maxFailedAttempts", fallback.maxFailedAttempts),
                lockoutMinutes = o.optLong("lockoutMinutes", fallback.lockoutMinutes),
                adminPinLockEnabled = o.optBoolean("adminPinLockEnabled", fallback.adminPinLockEnabled),
                maxDevicesPerStudent = o.optLong("maxDevicesPerStudent", fallback.maxDevicesPerStudent),
                maintenanceMode = o.optBoolean("maintenanceMode", fallback.maintenanceMode),
                maintenanceMessageHi = o.optString("maintenanceMessageHi", fallback.maintenanceMessageHi),
                maintenanceMessageEn = o.optString("maintenanceMessageEn", fallback.maintenanceMessageEn),
                minAppVersionCode = o.optLong("minAppVersionCode", fallback.minAppVersionCode),
                forceUpdateMessageHi = o.optString("forceUpdateMessageHi", fallback.forceUpdateMessageHi),
                forceUpdateMessageEn = o.optString("forceUpdateMessageEn", fallback.forceUpdateMessageEn),
                customLabels = labelsMap,
                navTabs = parseArr("navTabs", fallback.navTabs) {
                    NavTabConfig(it.optString("id"), it.optString("titleHi"), it.optString("titleEn"), it.optString("iconName", "HOME"), it.optBoolean("enabled", true), it.optLong("orderIndex"))
                },
                homeBlocks = parseArr("homeBlocks", fallback.homeBlocks) {
                    HomeBlockConfig(it.optString("id"), it.optString("titleHi"), it.optString("titleEn"), it.optBoolean("enabled", true), it.optLong("orderIndex"))
                },
                bannerSlides = parseArr("bannerSlides", fallback.bannerSlides) {
                    BannerSlide(it.optString("id"), it.optString("titleHi"), it.optString("titleEn"), it.optString("imageUrl"), it.optString("actionType", "URL"), it.optString("actionTarget"), it.optLong("startMillis"), it.optLong("endMillis"), it.optBoolean("enabled", true))
                },
                batches = parseArr("batches", fallback.batches) {
                    BatchInfo(it.optString("id"), it.optString("nameHi"), it.optString("nameEn"), it.optString("timing"), it.optString("startDate"), it.optString("feeText"))
                },
                feeTable = parseArr("feeTable", fallback.feeTable) {
                    FeeRow(it.optString("id"), it.optString("className"), it.optString("courseName"), it.optString("amount"), it.optString("discountNote"))
                },
                holidays = parseArr("holidays", fallback.holidays) {
                    HolidayItem(it.optString("id"), it.optString("dateLabel"), it.optString("titleHi"), it.optString("titleEn"), it.optString("eventType", "HOLIDAY"))
                },
                faqs = parseArr("faqs", fallback.faqs) {
                    FaqItem(it.optString("id"), it.optString("questionHi"), it.optString("questionEn"), it.optString("answerHi"), it.optString("answerEn"), it.optLong("orderIndex"))
                },
                testimonials = parseArr("testimonials", fallback.testimonials) {
                    TestimonialItem(it.optString("id"), it.optString("studentName"), it.optString("batchYear"), it.optString("quoteHi"), it.optString("quoteEn"))
                },
                customPages = parseArr("customPages", fallback.customPages) {
                    CustomPage(it.optString("id"), it.optString("titleHi"), it.optString("titleEn"), it.optString("bodyHi"), it.optString("bodyEn"), it.optString("imageUrl"), it.optString("buttonLabelHi"), it.optString("buttonUrl"), it.optString("pdfUrl"), it.optString("videoUrl"), it.optBoolean("showInMenu", true), it.optBoolean("showOnHome", false))
                },
                customButtons = parseArr("customButtons", fallback.customButtons) {
                    CustomActionCard(it.optString("id"), it.optString("titleHi"), it.optString("titleEn"), it.optString("subtitleHi"), it.optString("subtitleEn"), it.optString("actionType", "URL"), it.optString("actionTarget"), it.optString("iconName", "STAR"))
                },
                contacts = parseArr("contacts", fallback.contacts) {
                    ContactPerson(it.optString("id"), it.optString("name"), it.optString("role"), it.optString("phone"), it.optBoolean("enableCall", true), it.optBoolean("enableWhatsapp", true))
                }
            )
        } catch (_: Exception) {
            fallback
        }
    }

    fun toBrandingMap(config: InstituteConfig): Map<String, Any> = mapOf(
        "instituteName" to config.instituteName.take(100),
        "establishedYear" to config.establishedYear.take(20),
        "taglineHi" to config.taglineHi.take(240),
        "taglineEn" to config.taglineEn.take(240),
        "primaryColorHex" to config.primaryColorHex.take(20),
        "secondaryColorHex" to config.secondaryColorHex.take(20),
        "accentColorHex" to config.accentColorHex.take(20),
        "splashLogoUrl" to config.splashLogoUrl.take(1000),
        "headerLogoUrl" to config.headerLogoUrl.take(1000),
        "loginLogoUrl" to config.loginLogoUrl.take(1000),
        "reportCardLogoUrl" to config.reportCardLogoUrl.take(1000),
        "watermarkLogoUrl" to config.watermarkLogoUrl.take(1000),
        "fontFamily" to config.fontFamily.take(40),
        "defaultThemeMode" to config.defaultThemeMode.take(20),
        "homeBgType" to config.homeBgType.take(20)
    )

    fun toContactInfoMap(config: InstituteConfig): Map<String, Any> = mapOf(
        "address" to config.address.take(300),
        "latitude" to config.latitude,
        "longitude" to config.longitude,
        "mapsUrl" to config.mapsUrl.take(500),
        "primaryPhone" to config.primaryPhone.take(30),
        "primaryName" to config.primaryName.take(80),
        "secondaryPhone" to config.secondaryPhone.take(30),
        "secondaryName" to config.secondaryName.take(80),
        "tertiaryPhone" to config.tertiaryPhone.take(30),
        "instituteEmail" to config.instituteEmail.take(120),
        "inquiryWhatsappPhone" to config.inquiryWhatsappPhone.take(30),
        "openingHoursHi" to config.openingHoursHi.take(200),
        "openingHoursEn" to config.openingHoursEn.take(200),
        "trustLineHi" to config.trustLineHi.take(300),
        "trustLineEn" to config.trustLineEn.take(300)
    )

    fun toEnabledSectionsMap(config: InstituteConfig): Map<String, Any> = mapOf(
        "libraryEnabled" to config.libraryEnabled,
        "quizEnabled" to config.quizEnabled,
        "noticesEnabled" to config.noticesEnabled,
        "teachersEnabled" to config.teachersEnabled,
        "faqEnabled" to config.faqEnabled,
        "quotesEnabled" to config.quotesEnabled,
        "calculatorEnabled" to config.calculatorEnabled,
        "countdownEnabled" to config.countdownEnabled,
        "galleryEnabled" to config.galleryEnabled,
        "toppersEnabled" to config.toppersEnabled,
        "attendanceEnabled" to config.attendanceEnabled,
        "homeworkEnabled" to config.homeworkEnabled,
        "doubtsEnabled" to config.doubtsEnabled,
        "feesEnabled" to config.feesEnabled,
        "offlineDownloadEnabled" to config.offlineDownloadEnabled,
        "shareAppEnabled" to config.shareAppEnabled,
        "rateAppEnabled" to config.rateAppEnabled,
        "languageToggleEnabled" to config.languageToggleEnabled,
        "allowGuestMode" to config.allowGuestMode,
        "drawerEnabled" to config.drawerEnabled,
        "fabEnabled" to config.fabEnabled,
        "marqueeEnabled" to config.marqueeEnabled,
        "popupEnabled" to config.popupEnabled
    )

    fun applyFirestoreSnapshot(
        snap: DocumentSnapshot,
        fallback: InstituteConfig = DefaultSeedData.defaultConfig
    ): InstituteConfig {
        if (!snap.exists()) return fallback
        val raw = snap.getString("configJson")
        var cfg = if (!raw.isNullOrBlank()) fromJson(raw, fallback) else fallback

        val topName = snap.getString("instituteName")
        if (!topName.isNullOrBlank()) cfg = cfg.copy(instituteName = topName)
        snap.getBoolean("maintenanceMode")?.let { cfg = cfg.copy(maintenanceMode = it) }
        snap.getLong("minAppVersionCode")?.let { cfg = cfg.copy(minAppVersionCode = it) }

        @Suppress("UNCHECKED_CAST")
        val branding = snap.get("branding") as? Map<String, Any?>
        if (branding != null) {
            fun str(k: String, def: String) = (branding[k] as? String) ?: def
            cfg = cfg.copy(
                instituteName = str("instituteName", cfg.instituteName),
                establishedYear = str("establishedYear", cfg.establishedYear),
                taglineHi = str("taglineHi", cfg.taglineHi),
                taglineEn = str("taglineEn", cfg.taglineEn),
                primaryColorHex = str("primaryColorHex", cfg.primaryColorHex),
                secondaryColorHex = str("secondaryColorHex", cfg.secondaryColorHex),
                accentColorHex = str("accentColorHex", cfg.accentColorHex),
                splashLogoUrl = str("splashLogoUrl", cfg.splashLogoUrl),
                headerLogoUrl = str("headerLogoUrl", cfg.headerLogoUrl),
                loginLogoUrl = str("loginLogoUrl", cfg.loginLogoUrl),
                reportCardLogoUrl = str("reportCardLogoUrl", cfg.reportCardLogoUrl),
                watermarkLogoUrl = str("watermarkLogoUrl", cfg.watermarkLogoUrl),
                fontFamily = str("fontFamily", cfg.fontFamily),
                defaultThemeMode = str("defaultThemeMode", cfg.defaultThemeMode),
                homeBgType = str("homeBgType", cfg.homeBgType)
            )
        }

        @Suppress("UNCHECKED_CAST")
        val contact = snap.get("contactInfo") as? Map<String, Any?>
        if (contact != null) {
            fun str(k: String, def: String) = (contact[k] as? String) ?: def
            fun dbl(k: String, def: Double) = (contact[k] as? Number)?.toDouble() ?: def
            cfg = cfg.copy(
                address = str("address", cfg.address),
                latitude = dbl("latitude", cfg.latitude),
                longitude = dbl("longitude", cfg.longitude),
                mapsUrl = str("mapsUrl", cfg.mapsUrl),
                primaryPhone = str("primaryPhone", cfg.primaryPhone),
                primaryName = str("primaryName", cfg.primaryName),
                secondaryPhone = str("secondaryPhone", cfg.secondaryPhone),
                secondaryName = str("secondaryName", cfg.secondaryName),
                tertiaryPhone = str("tertiaryPhone", cfg.tertiaryPhone),
                instituteEmail = str("instituteEmail", cfg.instituteEmail),
                inquiryWhatsappPhone = str("inquiryWhatsappPhone", cfg.inquiryWhatsappPhone),
                openingHoursHi = str("openingHoursHi", cfg.openingHoursHi),
                openingHoursEn = str("openingHoursEn", cfg.openingHoursEn),
                trustLineHi = str("trustLineHi", cfg.trustLineHi),
                trustLineEn = str("trustLineEn", cfg.trustLineEn)
            )
        }

        @Suppress("UNCHECKED_CAST")
        val sections = snap.get("enabledSections") as? Map<String, Any?>
        if (sections != null) {
            fun flag(k: String, def: Boolean) = (sections[k] as? Boolean) ?: def
            cfg = cfg.copy(
                libraryEnabled = flag("libraryEnabled", cfg.libraryEnabled),
                quizEnabled = flag("quizEnabled", cfg.quizEnabled),
                noticesEnabled = flag("noticesEnabled", cfg.noticesEnabled),
                teachersEnabled = flag("teachersEnabled", cfg.teachersEnabled),
                faqEnabled = flag("faqEnabled", cfg.faqEnabled),
                quotesEnabled = flag("quotesEnabled", cfg.quotesEnabled),
                calculatorEnabled = flag("calculatorEnabled", cfg.calculatorEnabled),
                countdownEnabled = flag("countdownEnabled", cfg.countdownEnabled),
                galleryEnabled = flag("galleryEnabled", cfg.galleryEnabled),
                toppersEnabled = flag("toppersEnabled", cfg.toppersEnabled),
                attendanceEnabled = flag("attendanceEnabled", cfg.attendanceEnabled),
                homeworkEnabled = flag("homeworkEnabled", cfg.homeworkEnabled),
                doubtsEnabled = flag("doubtsEnabled", cfg.doubtsEnabled),
                feesEnabled = flag("feesEnabled", cfg.feesEnabled),
                offlineDownloadEnabled = flag("offlineDownloadEnabled", cfg.offlineDownloadEnabled),
                shareAppEnabled = flag("shareAppEnabled", cfg.shareAppEnabled),
                rateAppEnabled = flag("rateAppEnabled", cfg.rateAppEnabled),
                languageToggleEnabled = flag("languageToggleEnabled", cfg.languageToggleEnabled),
                allowGuestMode = flag("allowGuestMode", cfg.allowGuestMode),
                drawerEnabled = flag("drawerEnabled", cfg.drawerEnabled),
                fabEnabled = flag("fabEnabled", cfg.fabEnabled),
                marqueeEnabled = flag("marqueeEnabled", cfg.marqueeEnabled),
                popupEnabled = flag("popupEnabled", cfg.popupEnabled)
            )
        }
        return cfg
    }
}
