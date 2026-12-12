package com.savoj.volumpdf.core.ads

import android.app.Activity
import android.content.Context
import android.view.View
import android.view.ViewGroup
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.AdView
import com.google.android.ump.ConsentInformation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify

class AdMobAdsManagerTest {

    private lateinit var mockContext: Context
    private lateinit var mockActivity: Activity
    private lateinit var mockConsentInformation: ConsentInformation

    @Before
    fun setUp() {
        mockContext = mock(Context::class.java)
        mockActivity = mock(Activity::class.java)
        mockConsentInformation = mock(ConsentInformation::class.java)

        `when`(mockActivity.applicationContext).thenReturn(mockContext)
        `when`(mockConsentInformation.consentStatus).thenReturn(ConsentInformation.ConsentStatus.NOT_REQUIRED)
        `when`(mockConsentInformation.canRequestAds()).thenReturn(true)
    }

    @Test
    fun testTestAdUnitIdsAreConfiguredCorrectly() {
        // Офіційні тестові ідентифікатори Google AdMob повинні бути встановлені
        assertTrue(AdMobAdsManager.TEST_APP_ID.startsWith("ca-app-pub-3940256099942544"))
        assertTrue(AdMobAdsManager.TEST_BANNER_AD_UNIT_ID.startsWith("ca-app-pub-3940256099942544"))
        assertTrue(AdMobAdsManager.TEST_INTERSTITIAL_AD_UNIT_ID.startsWith("ca-app-pub-3940256099942544"))
        assertEquals(300000L, AdMobAdsManager.DEFAULT_COOLDOWN_MS)
    }

    @Test
    fun testConsentStatusEnumValues() {
        val statuses = ConsentStatus.values()
        assertTrue(statuses.contains(ConsentStatus.UNKNOWN))
        assertTrue(statuses.contains(ConsentStatus.REQUIRED_NOT_OBTAINED))
        assertTrue(statuses.contains(ConsentStatus.OBTAINED))
        assertTrue(statuses.contains(ConsentStatus.NOT_REQUIRED))
    }

    @Test
    fun testShowActionInterstitialCooldownActiveDismissesImmediately() {
        val manager = AdMobAdsManager(
            mockContext,
            cooldownDurationMs = 5000L,
            consentInfoProvider = { mockConsentInformation }
        )
        // Встановлюємо останній показ на теперішній момент
        manager.setLastInterstitialShowTimestampForTesting(System.currentTimeMillis())

        var dismissedCalled = false
        manager.showActionInterstitial(mockActivity) {
            dismissedCalled = true
        }

        assertTrue("Якщо кулдаун активний, onDismissed має викликатися негайно", dismissedCalled)
    }

    @Test
    fun testShowActionInterstitialNoAdCachedDismissesImmediately() {
        val manager = AdMobAdsManager(
            mockContext,
            cooldownDurationMs = 5000L,
            consentInfoProvider = { mockConsentInformation }
        )
        // Встановлюємо останній показ 10 секунд тому (кулдаун пройшов)
        manager.setLastInterstitialShowTimestampForTesting(System.currentTimeMillis() - 10000L)

        var dismissedCalled = false
        manager.showActionInterstitial(mockActivity) {
            dismissedCalled = true
        }

        assertTrue("Якщо оголошення ще не закешоване, onDismissed має викликатися негайно", dismissedCalled)
        assertFalse(manager.hasCachedInterstitial())
    }

    @Test
    fun privacyOptionsRequiredIsTrueOnlyWhenUmpSaysRequired() {
        `when`(mockConsentInformation.privacyOptionsRequirementStatus)
            .thenReturn(ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED)
        val required = AdMobAdsManager(mockContext, consentInfoProvider = { mockConsentInformation })
        assertTrue(required.isPrivacyOptionsRequired())

        `when`(mockConsentInformation.privacyOptionsRequirementStatus)
            .thenReturn(ConsentInformation.PrivacyOptionsRequirementStatus.NOT_REQUIRED)
        assertFalse(required.isPrivacyOptionsRequired())

        `when`(mockConsentInformation.privacyOptionsRequirementStatus)
            .thenReturn(ConsentInformation.PrivacyOptionsRequirementStatus.UNKNOWN)
        assertFalse(required.isPrivacyOptionsRequired())
    }

    @Test
    fun privacyOptionsNotRequiredWhenConsentInfoUnavailable() {
        val manager = AdMobAdsManager(mockContext, consentInfoProvider = { null })
        assertFalse(manager.isPrivacyOptionsRequired())
    }

    @Test
    @Suppress("DEPRECATION")
    fun requestConfigurationIsFor13PlusAudience() {
        val config = AdMobAdsManager.buildRequestConfiguration()
        assertEquals(RequestConfiguration.MAX_AD_CONTENT_RATING_PG, config.maxAdContentRating)
        // Застосунок не для дітей до 13: child-directed не ставимо
        assertEquals(
            RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_UNSPECIFIED,
            config.tagForChildDirectedTreatment
        )
        assertEquals(
            RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_UNSPECIFIED,
            config.tagForUnderAgeOfConsent
        )
    }

    @Test
    fun afterPrivacyOptionsWithConsentSdkIsInitializedWithoutRestart() {
        // Раніше відмова: SDK не ініціалізовано; потім у «Налаштуваннях конфіденційності» дали згоду.
        `when`(mockConsentInformation.canRequestAds()).thenReturn(false)
        val manager = AdMobAdsManager(mockContext, consentInfoProvider = { mockConsentInformation })
        assertFalse(manager.isMobileAdsInitializedForTesting())

        `when`(mockConsentInformation.canRequestAds()).thenReturn(true)
        manager.onPrivacyOptionsClosed(mockConsentInformation, mockContext)

        assertTrue(manager.isMobileAdsInitializedForTesting())
    }

    @Test
    fun afterPrivacyOptionsWithoutConsentSdkStaysUninitialized() {
        `when`(mockConsentInformation.canRequestAds()).thenReturn(false)
        val manager = AdMobAdsManager(mockContext, consentInfoProvider = { mockConsentInformation })

        manager.onPrivacyOptionsClosed(mockConsentInformation, mockContext)

        assertFalse(manager.isMobileAdsInitializedForTesting())
    }

    @Test
    fun destroyBannersInDestroysOnlyAdViewsOfThatContainer() {
        val manager = AdMobAdsManager(mockContext, consentInfoProvider = { mockConsentInformation })
        // Банер бібліотеки лежить у контейнері MainActivity (під ToolsActivity у стеку)
        val libraryBanner = mock(AdView::class.java)
        val libraryContainer = mock(ViewGroup::class.java)
        `when`(libraryContainer.childCount).thenReturn(1)
        `when`(libraryContainer.getChildAt(0)).thenReturn(libraryBanner)
        // Банер екрана інструментів лежить у власному контейнері
        val toolsBanner = mock(AdView::class.java)
        val toolsContainer = mock(ViewGroup::class.java)
        `when`(toolsContainer.childCount).thenReturn(1)
        `when`(toolsContainer.getChildAt(0)).thenReturn(toolsBanner)

        manager.destroyBannersIn(toolsContainer)

        verify(toolsContainer).removeAllViews()
        verify(toolsBanner).destroy()
        verify(libraryContainer, never()).removeAllViews()
        verify(libraryBanner, never()).destroy()

        manager.destroyBannersIn(libraryContainer)
        verify(libraryBanner).destroy()
    }

    @Test
    fun destroyBannersInIgnoresNonAdViewChildren() {
        val manager = AdMobAdsManager(mockContext, consentInfoProvider = { mockConsentInformation })
        val other = mock(View::class.java)
        val ad = mock(AdView::class.java)
        val container = mock(ViewGroup::class.java)
        `when`(container.childCount).thenReturn(2)
        `when`(container.getChildAt(0)).thenReturn(other)
        `when`(container.getChildAt(1)).thenReturn(ad)

        manager.destroyBannersIn(container)

        verify(ad).destroy()
    }
}
