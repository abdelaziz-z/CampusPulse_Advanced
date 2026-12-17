// Ask "Are you sure?" before forms marked with data-confirm (delete, cancel, ...)
document.querySelectorAll('form[data-confirm]').forEach(function (form) {
    form.addEventListener('submit', function (e) {
        if (!confirm(form.getAttribute('data-confirm'))) {
            e.preventDefault();
        }
    });
});

// Organizer attendance page: picking an event in the drop-down reloads the page
document.querySelectorAll('select[data-autosubmit]').forEach(function (select) {
    select.addEventListener('change', function () {
        select.form.submit();
    });
});
