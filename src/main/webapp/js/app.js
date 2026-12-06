/* Online Voting System - client-side behaviour */
(function () {
    'use strict';

    // Ask for confirmation before submitting forms marked with data-confirm
    document.querySelectorAll('form[data-confirm]').forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (!window.confirm(form.getAttribute('data-confirm'))) {
                event.preventDefault();
            }
        });
    });

    // Registration: check that both passwords match before sending the form
    var registerForm = document.querySelector('form[data-match-passwords]');
    if (registerForm) {
        var confirmInput = registerForm.querySelector('#confirmPassword');
        var check = function () {
            var same = registerForm.querySelector('#password').value === confirmInput.value;
            confirmInput.setCustomValidity(same ? '' : 'Passwords do not match');
        };
        registerForm.addEventListener('input', check);
    }

    // Admin election page: real-time vote tally, refreshed every 3 seconds while the election is ACTIVE
    var results = document.getElementById('live-results');
    if (results && results.dataset.live === 'true') {
        var summary = document.getElementById('tally-summary');
        var api = results.dataset.api;

        var render = function (data) {
            var total = data.totalVotes;
            var turnout = data.eligibleVoters > 0 ? (total * 100 / data.eligibleVoters).toFixed(1) : '0.0';
            summary.textContent = 'Total votes: ' + total + '  |  Turnout: ' + turnout + '% of ' +
                data.eligibleVoters + ' active voters  |  Updated ' + new Date().toLocaleTimeString();

            results.replaceChildren();
            data.candidates.forEach(function (c) {
                var percent = total > 0 ? (c.votes * 100 / total) : 0;

                var row = document.createElement('div');
                row.className = 'result-row';

                var label = document.createElement('div');
                label.className = 'result-label';
                var name = document.createElement('span');
                name.textContent = c.party ? c.name + ' · ' + c.party : c.name; // textContent = no XSS
                var count = document.createElement('span');
                count.textContent = c.votes + ' (' + percent.toFixed(1) + '%)';
                label.append(name, count);

                var bar = document.createElement('div');
                bar.className = 'bar';
                var fill = document.createElement('div');
                fill.className = 'bar-fill';
                fill.style.width = percent + '%';
                bar.appendChild(fill);

                row.append(label, bar);
                results.appendChild(row);
            });

            if (data.status !== 'ACTIVE') {
                window.location.reload(); // election was closed elsewhere
            }
        };

        var refresh = function () {
            fetch(api, { headers: { 'Accept': 'application/json' }, cache: 'no-store' })
                .then(function (res) {
                    if (!res.ok) { throw new Error('HTTP ' + res.status); }
                    return res.json();
                })
                .then(render)
                .catch(function () {
                    summary.textContent = 'Live updates paused. Retrying...';
                });
        };

        refresh();
        setInterval(refresh, 3000);
    }
})();
