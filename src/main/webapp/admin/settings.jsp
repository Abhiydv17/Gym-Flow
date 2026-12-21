<%@ include file="../includes/header.jsp" %>

<div class="container mt-4">
    <h3>⚙️ Gym Settings</h3>
    <p class="text-muted">Members pay their fees to this UPI ID from their own dashboard.
        Set your real UPI ID here - no payment gateway, no commission.</p>

    <c:if test="${param.msg == 'settings_saved'}"><div class="alert alert-success">Settings saved. Members will now pay to this UPI ID.</div></c:if>
    <c:if test="${param.msg == 'settings_invalid'}"><div class="alert alert-danger">Please enter a gym name and a valid UPI ID (like yourgym@okhdfcbank).</div></c:if>
    <c:if test="${settings.demoUpi}"><div class="alert alert-warning">Demo UPI ID is active (${settings.upiId}). Replace it with your real UPI ID to receive fee payments.</div></c:if>

    <div class="card shadow-sm mt-3" style="max-width:560px;">
        <div class="card-header fw-bold">💳 UPI fee payments</div>
        <div class="card-body">
            <form action="settings" method="post">
                <div class="mb-3">
                    <label class="form-label">Gym / payee name (shown in member's UPI app)</label>
                    <input type="text" class="form-control" name="gymName" value="${settings.gymName}" maxlength="100" required>
                </div>
                <div class="mb-3">
                    <label class="form-label">UPI ID</label>
                    <input type="text" class="form-control" name="upiId" value="${settings.upiId}"
                           placeholder="yourgym@okhdfcbank" maxlength="100" required>
                </div>
                <button type="submit" class="btn btn-success">Save Settings</button>
            </form>
            <hr>
            <p class="text-muted mb-0" style="font-size:.92rem;">
                How it works: member taps <strong>Pay via UPI</strong> on their dashboard, scans the QR
                (amount pre-filled) and taps <strong>I have paid</strong>. The fee then appears under
                <strong>Fees → UPI payments awaiting verification</strong> - check your UPI account and
                Approve to mark it PAID, or Reject if the money did not arrive.</p>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jsp" %>
