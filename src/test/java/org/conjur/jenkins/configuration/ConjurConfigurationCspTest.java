package org.conjur.jenkins.configuration;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import hudson.model.FreeStyleProject;
import java.util.List;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.HtmlButton;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlSelect;
import org.junit.Rule;
import org.junit.Test;
import org.jvnet.hudson.test.JenkinsRule;

public class ConjurConfigurationCspTest {

    @Rule
    public JenkinsRule j = new JenkinsRule();

    @Test
    public void globalConfigurePageAvoidsInlineJavaScriptAndHandlesInteractions() throws Exception {
        try (JenkinsRule.WebClient wc = j.createWebClient()) {
            HtmlPage page = wc.goTo("configure");

            List<DomElement> inlineHandlerEls = page.getByXPath(
                    "//*[@onkeypress='validateNumber(event)' or @onchange='validateJWTButton(this)' or @onclick='discoLaunchNow(this)']");
            assertTrue("Expected no inline Conjur/DisCo event handler attributes", inlineHandlerEls.isEmpty());

            List<DomElement> inlineScripts = page.getByXPath(
                    "//script[not(@src) and (contains(., 'showOrHideJwtButton') or contains(., 'discoAuthMode') or contains(., 'discoLaunchNow') or contains(., 'conjurChoosenAuthenticator'))]");
            assertTrue("Expected no inline Conjur/DisCo <script> blocks", inlineScripts.isEmpty());

            List<DomElement> numericInputs = page.getByXPath(
                    "//input[@name='keyLifetimeInMinutes' or @name='_.keyLifetimeInMinutes' or @name='tokenDurationInSeconds' or @name='_.tokenDurationInSeconds']");
            assertFalse("Expected numeric inputs on global configure page", numericInputs.isEmpty());
            for (DomElement input : numericInputs) {
                assertFalse("Expected no onkeypress attribute on numeric input", input.hasAttribute("onkeypress"));
            }

            HtmlSelect listAuthenticator = page.getHtmlElementById("listAuthenticator");
            assertNotNull(listAuthenticator);
            listAuthenticator.setSelectedAttribute("APIKey", true);
            assertFalse(page.getHtmlElementById("conjurGlobalJWTSection").isDisplayed());
            assertTrue(page.getHtmlElementById("conjurLocalAPIKeyCredentials").isDisplayed());

            listAuthenticator.setSelectedAttribute("Certificate", true);
            assertTrue(page.getHtmlElementById("conjurGlobalCertSection").isDisplayed());

            HtmlSelect discoAuthMode = page.getHtmlElementById("discoAuthMode");
            assertNotNull(discoAuthMode);
            assertFalse("Expected no onchange attribute on discoAuthMode", discoAuthMode.hasAttribute("onchange"));
            discoAuthMode.setSelectedAttribute("TWO_SECRETS", true);

            List<DomElement> twoSecretsBlocks = page.getByXPath("//*[@data-auth-mode='TWO_SECRETS']");
            List<DomElement> userPassBlocks = page.getByXPath("//*[@data-auth-mode='USERNAME_PASSWORD']");
            assertFalse(twoSecretsBlocks.isEmpty());
            assertFalse(userPassBlocks.isEmpty());
            assertTrue(twoSecretsBlocks.get(0).isDisplayed());
            assertFalse(userPassBlocks.get(0).isDisplayed());

            HtmlButton launchBtn = page.getHtmlElementById("discoLaunchNowBtn");
            assertNotNull(launchBtn);
            assertFalse("Expected no onclick attribute on discoLaunchNowBtn", launchBtn.hasAttribute("onclick"));
            launchBtn.click();
            wc.waitForBackgroundJavaScript(3000);

            String launchMsg = page.getHtmlElementById("disco-launch-msg").getTextContent().trim();
            assertFalse("Expected launch status update after clicking Run Discovery Now", launchMsg.isEmpty());
        }
    }

    @Test
    public void jobConfigurePageAvoidsInlineJavaScriptInConjurSection() throws Exception {
        FreeStyleProject project = j.createFreeStyleProject("conjur-csp-job");
        project.addProperty(new ConjurJITJobProperty<>(new ConjurConfiguration("https://conjur.example", "demo")));

        try (JenkinsRule.WebClient wc = j.createWebClient()) {
            HtmlPage jobPage = wc.goTo(project.getShortUrl() + "configure");

            List<DomElement> inlineHandlerEls = jobPage.getByXPath("//*[@onchange='validateJWTButton(this)']");
            assertTrue("Expected no inline onchange attributes on Conjur job config", inlineHandlerEls.isEmpty());

            List<DomElement> inlineScripts = jobPage.getByXPath(
                    "//script[not(@src) and (contains(., 'showOrHideJwtButton') or contains(., 'conjurChoosenAuthenticator'))]");
            assertTrue("Expected no inline <script> blocks in Conjur job config", inlineScripts.isEmpty());

            assertFalse(jobPage.getHtmlElementById("conjurChoosenAuthenticator").isDisplayed());
        }
    }
}
