<%@ include file="../includes/header.jsp" %>

<div class="container mt-4">
    <div class="gf-auth" style="max-width:520px;">
        <div class="card shadow">
            <div class="card-body p-4 text-center">
                <h3 class="mb-1">💳 Pay Fee via UPI</h3>
                <p class="text-muted mb-3">Scan the QR code with any UPI app (GPay / PhonePe / Paytm),
                    or tap the button on your phone.</p>

                <div class="gf-amount">₹ ${fee.amount}</div>
                <p class="text-muted mb-3">Fee due ${fee.dueDate} &middot; Paying to
                    <strong>${settings.gymName}</strong> (${settings.upiId})</p>

                <c:if test="${settings.demoUpi}">
                    <div class="alert alert-warning">Demo UPI ID is set - the gym owner needs to
                        add their real UPI ID in Settings before real payments.</div>
                </c:if>

                <c:choose>
                    <c:when test="${fee.status == 'VERIFY_PENDING'}">
                        <div class="alert alert-info mb-3">⏳ You have marked this fee as paid.
                            The gym owner will verify it in their UPI account and confirm shortly.</div>
                        <a class="btn btn-outline-light w-100" href="home">Back to My Gym</a>
                    </c:when>
                    <c:otherwise>
                        <div id="qrcode" class="gf-qr" data-upi="${upiLink}"></div>

                        <a class="btn btn-success w-100 mt-3" href="${upiLink}">📱 Pay ₹ ${fee.amount} in UPI App</a>

                        <form action="payfee" method="post" class="mt-3">
                            <input type="hidden" name="feeId" value="${fee.id}">
                            <button type="submit" class="btn btn-outline-light w-100">✅ I have paid</button>
                        </form>
                        <p class="text-muted mt-2 mb-0" style="font-size:.88rem;">
                            After paying, tap "I have paid". The owner verifies the payment
                            and your fee will show PAID.</p>
                        <a class="d-inline-block mt-3" href="home">← Back to My Gym</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/qrcodejs@1.0.0/qrcode.min.js"></script>
<script>
    (function () {
        var box = document.getElementById('qrcode');
        if (box && window.QRCode) {
            new QRCode(box, {
                text: box.getAttribute('data-upi'),
                width: 220,
                height: 220,
                correctLevel: QRCode.CorrectLevel.M
            });
        }
    })();
</script>

<%@ include file="../includes/footer.jsp" %>
