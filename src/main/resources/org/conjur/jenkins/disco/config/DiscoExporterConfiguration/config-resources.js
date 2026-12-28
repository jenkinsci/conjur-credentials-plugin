(function () {
    function updateStatus() {
        fetch(rootURL + '/descriptor/org.conjur.jenkins.disco.config.DiscoExporterConfiguration/progress', {
            credentials: 'same-origin'
        })
            .then(function (r) { return r.json(); })
            .then(function (data) {
                var el = document.getElementById('disco-status-text');
                if (el) {
                    el.textContent = 'Status: ' + (data.status || 'IDLE') +
                        (data.message ? ' \u2014 ' + data.message : '');
                }
            })
            .catch(function () {});
    }

    Behaviour.specify('#discoAuthMode', 'disco-exporter-auth-mode', 0, function (sel) {
        function syncBlocks() {
            var mode = sel.value;
            document.querySelectorAll('.disco-auth-block').forEach(function (block) {
                block.style.display = (block.dataset.authMode === mode) ? '' : 'none';
            });
        }

        sel.addEventListener('change', syncBlocks);
        syncBlocks();
    });

    Behaviour.specify('#disco-status-text', 'disco-exporter-status-poll', 0, function (el) {
        if (el.dataset.discoPollInitialized) {
            return;
        }
        el.dataset.discoPollInitialized = 'true';
        updateStatus();
        setInterval(updateStatus, 10000);
    });

    Behaviour.specify('#discoLaunchNowBtn', 'disco-exporter-launch-now', 0, function (btn) {
        btn.addEventListener('click', function () {
            btn.disabled = true;
            var msg = document.getElementById('disco-launch-msg');
            if (msg) {
                msg.textContent = 'Starting\u2026';
            }

            var body = 'json=%7B%7D';
            if (typeof crumb !== 'undefined' && crumb && crumb.fieldName) {
                body += '&' + crumb.fieldName + '=' + crumb.value;
            }

            fetch(rootURL + '/descriptor/org.conjur.jenkins.disco.config.DiscoExporterConfiguration/launchNow', {
                method: 'POST',
                credentials: 'same-origin',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: body
            })
                .then(function (r) {
                    if (msg) {
                        msg.textContent = r.ok ? 'Discovery started.' : 'Error: HTTP ' + r.status;
                    }
                    setTimeout(function () { btn.disabled = false; }, 5000);
                })
                .catch(function () {
                    if (msg) {
                        msg.textContent = 'Request failed.';
                    }
                    btn.disabled = false;
                });
        });
    });
})();
