(function () {
    function showOrHideJwtButton(selectElement) {
        var jwtValidateButton = document.getElementById('jwtValidateButton');
        if (!jwtValidateButton) {
            return;
        }
        if (selectElement.value === 'none' || selectElement.value === '') {
            jwtValidateButton.style.display = 'block';
        } else {
            jwtValidateButton.style.display = 'none';
        }
    }

    function updateAuthenticationSections() {
        var conjurChoosenAuthenticator = document.getElementById('conjurChoosenAuthenticator');
        var globalAuthenticator = document.getElementsByName('globalAuthenticator')[0];
        var conjurLocalAPIKeyCredentials = document.getElementById('conjurLocalAPIKeyCredentials');
        var conjurLocalTokenClaims = document.getElementById('conjurLocalTokenClaims');
        var certFields = document.getElementById('conjurCertFields');
        if (!conjurChoosenAuthenticator || !globalAuthenticator) {
            return;
        }
        conjurChoosenAuthenticator.style.display = 'none';
        if (globalAuthenticator.value === 'APIKey') {
            if (conjurLocalTokenClaims) {
                conjurLocalTokenClaims.style.display = 'none';
            }
            if (conjurLocalAPIKeyCredentials) {
                conjurLocalAPIKeyCredentials.style.display = 'block';
            }
            if (certFields) {
                certFields.style.display = 'none';
            }
        } else if (globalAuthenticator.value === 'JWT') {
            if (conjurLocalTokenClaims) {
                conjurLocalTokenClaims.style.display = 'block';
            }
            if (conjurLocalAPIKeyCredentials) {
                conjurLocalAPIKeyCredentials.style.display = 'none';
            }
            if (certFields) {
                certFields.style.display = 'none';
            }
        } else if (globalAuthenticator.value === 'Certificate') {
            if (conjurLocalTokenClaims) {
                conjurLocalTokenClaims.style.display = 'none';
            }
            if (conjurLocalAPIKeyCredentials) {
                conjurLocalAPIKeyCredentials.style.display = 'none';
            }
            if (certFields) {
                certFields.style.display = 'block';
            }
        }
    }

    Behaviour.specify("select[name='_.credentialID']", 'conjur-configuration-credential', 0, function (credentialSelect) {
        credentialSelect.addEventListener('change', function () {
            showOrHideJwtButton(credentialSelect);
        });
        if (!document.getElementById('listAuthenticator')) {
            showOrHideJwtButton(credentialSelect);
        }
    });

    Behaviour.specify('#conjurChoosenAuthenticator', 'conjur-configuration-auth', 0, function () {
        updateAuthenticationSections();
    });
})();
