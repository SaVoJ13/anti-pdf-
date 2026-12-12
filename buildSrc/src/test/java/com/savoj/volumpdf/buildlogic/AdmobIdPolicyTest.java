package com.savoj.volumpdf.buildlogic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.savoj.volumpdf.buildlogic.AdmobIdPolicy.AdmobIds;
import com.savoj.volumpdf.buildlogic.AdmobIdPolicy.AdmobPolicyException;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Матриця правила варіанта А: {debug, release} × {без прапорця, з прапорцем} × {є файл, немає файла} ×
 * {QA-суфікс, без суфікса}. «Бойові» значення тут ФЕЙКОВІ (видавець 0000000000000001), у тимчасовому файлі.
 */
public class AdmobIdPolicyTest {

    // Фейкові «бойові» значення: правильний формат, неіснуючий видавець.
    private static final String FAKE_PUB = "ca-app-pub-0000000000000001";
    private static final String FAKE_APP = FAKE_PUB + "~0000000001";
    private static final String FAKE_BANNER = FAKE_PUB + "/0000000002";
    private static final String FAKE_INTER = FAKE_PUB + "/0000000003";

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private File write(String content) throws IOException {
        File f = new File(tmp.newFolder(), "admob.properties");
        Files.write(f.toPath(), content.getBytes(StandardCharsets.ISO_8859_1));
        return f;
    }

    private File fakeProductionFile() throws IOException {
        return write("admob.appId=" + FAKE_APP + "\nadmob.bannerAdUnitId=" + FAKE_BANNER
                + "\nadmob.interstitialAdUnitId=" + FAKE_INTER + "\n");
    }

    private File missingFile() throws IOException {
        return new File(tmp.newFolder(), "admob.properties");
    }

    private enum Expect { TEST, PRODUCTION, FAIL }

    private static Expect expected(boolean release, boolean flag, boolean file, boolean suffix) {
        if (flag && suffix) return Expect.FAIL;
        if (!flag || !release) return Expect.TEST;
        return file ? Expect.PRODUCTION : Expect.FAIL;
    }

    @Test
    public void fullMatrixOf16Cases() throws IOException {
        List<String> rows = new ArrayList<>();
        int checked = 0;
        for (boolean release : new boolean[]{false, true}) {
            for (boolean flag : new boolean[]{false, true}) {
                for (boolean hasFile : new boolean[]{true, false}) {
                    for (boolean suffix : new boolean[]{false, true}) {
                        File f = hasFile ? fakeProductionFile() : missingFile();
                        Expect want = expected(release, flag, hasFile, suffix);
                        Expect got;
                        try {
                            AdmobIds ids = AdmobIdPolicy.select(flag, release, suffix, f);
                            got = ids.production ? Expect.PRODUCTION : Expect.TEST;
                            if (got == Expect.TEST) {
                                assertSame(AdmobIdPolicy.TEST, ids);
                            } else {
                                assertEquals(FAKE_APP, ids.appId);
                                assertEquals(FAKE_BANNER, ids.banner);
                                assertEquals(FAKE_INTER, ids.interstitial);
                            }
                        } catch (AdmobPolicyException e) {
                            got = Expect.FAIL;
                            assertNoIdsIn(e.getMessage());
                        }
                        String row = (release ? "release" : "debug") + (flag ? " +flag" : " -flag")
                                + (hasFile ? " +file" : " -file") + (suffix ? " +suffix" : " -suffix");
                        rows.add(row + " -> " + got);
                        assertEquals(row, want, got);
                        checked++;
                    }
                }
            }
        }
        assertEquals(16, checked);
        // Рівно один бойовий випадок: release + прапорець + файл + без суфікса.
        assertEquals(1, rows.stream().filter(r -> r.endsWith("PRODUCTION")).count());
        assertTrue(rows.contains("release +flag +file -suffix -> PRODUCTION"));
    }

    @Test
    public void withoutFlagReleaseIsTestEvenWithValidProductionFile() throws IOException {
        AdmobIds ids = AdmobIdPolicy.select(false, true, false, fakeProductionFile());
        assertFalse(ids.production);
        assertTrue(ids.appId.startsWith(AdmobIdPolicy.TEST_PUBLISHER + "~"));
        assertTrue(ids.banner.startsWith(AdmobIdPolicy.TEST_PUBLISHER + "/"));
        assertTrue(ids.interstitial.startsWith(AdmobIdPolicy.TEST_PUBLISHER + "/"));
    }

    @Test
    public void withoutFlagFileIsNotOpenedAtAll() throws IOException {
        // Зламаний файл (і навіть каталог замість файла) не впливає на збірку без прапорця.
        assertSame(AdmobIdPolicy.TEST, AdmobIdPolicy.select(false, true, false, write("admob.appId=garbage\n")));
        File dir = tmp.newFolder("admob.properties");
        assertSame(AdmobIdPolicy.TEST, AdmobIdPolicy.select(false, true, false, dir));
        assertSame(AdmobIdPolicy.TEST, AdmobIdPolicy.select(true, false, false, write("broken")));
    }

    @Test
    public void productionFailsOnMissingKeyNamingOnlyTheKey() throws IOException {
        File f = write("admob.appId=" + FAKE_APP + "\nadmob.bannerAdUnitId=" + FAKE_BANNER + "\n");
        AdmobPolicyException e = expectFail(() -> AdmobIdPolicy.select(true, true, false, f));
        assertTrue(e.getMessage().contains(AdmobIdPolicy.KEY_INTERSTITIAL));
        assertFalse(e.getMessage().contains(AdmobIdPolicy.KEY_APP_ID));
        assertNoIdsIn(e.getMessage());
    }

    @Test
    public void productionFailsOnBadFormatMixedPublishersAndTestIds() throws IOException {
        String t = AdmobIdPolicy.TEST_PUBLISHER;
        String[] bad = {
                "admob.appId=" + FAKE_PUB + "/0000000001\nadmob.bannerAdUnitId=" + FAKE_BANNER + "\nadmob.interstitialAdUnitId=" + FAKE_INTER,
                "admob.appId=" + FAKE_APP + "\nadmob.bannerAdUnitId=" + FAKE_PUB + "~0000000002\nadmob.interstitialAdUnitId=" + FAKE_INTER,
                "admob.appId=" + FAKE_APP + "\nadmob.bannerAdUnitId=" + FAKE_BANNER + "\nadmob.interstitialAdUnitId=ca-app-pub-0000000000000002/0000000003",
                "admob.appId=" + t + "~3347511713\nadmob.bannerAdUnitId=" + t + "/6300978111\nadmob.interstitialAdUnitId=" + t + "/1033173712",
                "admob.appId=\nadmob.bannerAdUnitId=\nadmob.interstitialAdUnitId=",
        };
        for (String content : bad) {
            File f = write(content);
            AdmobPolicyException e = expectFail(() -> AdmobIdPolicy.select(true, true, false, f));
            assertNoIdsIn(e.getMessage());
        }
    }

    @Test
    public void productionFailsWhenBannerAndInterstitialIdsAreEqual() throws IOException {
        File f = write("admob.appId=" + FAKE_APP + "\nadmob.bannerAdUnitId=" + FAKE_BANNER
                + "\nadmob.interstitialAdUnitId=" + FAKE_BANNER + "\n");
        AdmobPolicyException e = expectFail(() -> AdmobIdPolicy.select(true, true, false, f));
        assertTrue(e.getMessage().contains("однакові"));
        assertNoIdsIn(e.getMessage());
        // Без прапорця і в debug файл не відкривається: помилки немає.
        assertEquals(AdmobIdPolicy.TEST, AdmobIdPolicy.select(false, true, false, f));
        assertEquals(AdmobIdPolicy.TEST, AdmobIdPolicy.select(true, false, false, f));
        // Різні блоки в тому ж видавці проходять.
        assertTrue(AdmobIdPolicy.select(true, true, false, fakeProductionFile()).production);
    }

    @Test
    public void qaCopyDetection() {
        assertFalse(AdmobIdPolicy.isQaCopy(null, AdmobIdPolicy.BASE_APPLICATION_ID));
        assertFalse(AdmobIdPolicy.isQaCopy("", AdmobIdPolicy.BASE_APPLICATION_ID));
        assertTrue(AdmobIdPolicy.isQaCopy(".rc5qa", AdmobIdPolicy.BASE_APPLICATION_ID));
        assertTrue(AdmobIdPolicy.isQaCopy(null, AdmobIdPolicy.BASE_APPLICATION_ID + ".sigqa"));
        AdmobPolicyException e = expectFail(() -> AdmobIdPolicy.requireNotQaCopy(true, true));
        assertTrue(e.getMessage().contains("QA-копі"));
        AdmobIdPolicy.requireNotQaCopy(false, true);
        AdmobIdPolicy.requireNotQaCopy(true, false);
    }

    @Test
    public void productionFlagParsing() {
        assertTrue(AdmobIdPolicy.isProductionFlag("true"));
        assertTrue(AdmobIdPolicy.isProductionFlag("TRUE"));
        assertFalse(AdmobIdPolicy.isProductionFlag(null));
        assertFalse(AdmobIdPolicy.isProductionFlag(""));
        assertFalse(AdmobIdPolicy.isProductionFlag("false"));
        assertFalse(AdmobIdPolicy.isProductionFlag("yes"));
    }

    @Test
    public void verifyReturnsOnlyLabelsAndNeverPrintsIds() throws IOException {
        AdmobIds prod = AdmobIdPolicy.select(true, true, false, fakeProductionFile());
        AdmobIds test = AdmobIdPolicy.TEST;
        assertEquals("бойовий", AdmobIdPolicy.verify("App ID", "release", FAKE_APP, prod, prod.appId));
        assertEquals("тестовий", AdmobIdPolicy.verify("App ID", "release", test.appId, test, test.appId));
        // Розбіжності: бойовий замість тестового, тестовий замість бойового, порожнє значення.
        assertNoIdsIn(expectFail(() -> AdmobIdPolicy.verify("App ID", "release", FAKE_APP, test, test.appId)).getMessage());
        assertNoIdsIn(expectFail(() -> AdmobIdPolicy.verify("App ID", "release", test.appId, prod, prod.appId)).getMessage());
        assertNoIdsIn(expectFail(() -> AdmobIdPolicy.verify("App ID", "release", "", test, test.appId)).getMessage());
        assertFalse(prod.toString().contains(FAKE_PUB));
        assertFalse(test.toString().contains(AdmobIdPolicy.TEST_PUBLISHER));
    }

    private static void assertNoIdsIn(String message) {
        assertNotNull(message);
        assertFalse("повідомлення містить ID: " + message, message.matches("(?s).*ca-app-pub-\\d{16}[~/]\\d{10}.*"));
        assertFalse("повідомлення містить видавця: " + message, message.contains("0000000000000001")
                || message.contains("3940256099942544"));
    }

    private interface Action { void run(); }

    private static AdmobPolicyException expectFail(Action a) {
        try {
            a.run();
        } catch (AdmobPolicyException e) {
            return e;
        }
        fail("очікувалась AdmobPolicyException");
        return null;
    }
}
