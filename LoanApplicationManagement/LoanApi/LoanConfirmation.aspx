<%@ Page Language="C#" CodeBehind="LoanConfirmation.aspx.cs" Inherits="LoanApi.LoanConfirmation" %>
<!DOCTYPE html>
<html lang="en">
<head runat="server">
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1" />
    <title>Loan confirmation</title>
    <link rel="stylesheet" href="Content/loans.css" />
</head>
<body>
<header class="header"><div class="shell brand"><span class="logo" aria-hidden="true">LM</span><h1>Loan Management System</h1></div></header>
<main class="shell">
    <div class="intro"><h2 id="confirmationTitle">Loan confirmation</h2></div>
    <section class="panel" aria-labelledby="confirmationTitle">
        <p id="confirmationMessage" role="status"><%: ConfirmationMessage %></p>
        <% if (SavedLoan != null) { %>
        <dl id="confirmationDetails" class="fields">
            <div><dt>Loan ID</dt><dd id="confirmedLoanId"><%: SavedLoan.Id %></dd></div>
            <div><dt>Customer name</dt><dd id="confirmedCustomerName"><%: SavedLoan.CustomerName %></dd></div>
            <div><dt>Email address</dt><dd id="confirmedEmail"><%: SavedLoan.Email %></dd></div>
            <div><dt>Loan amount</dt><dd id="confirmedAmount"><%: FormattedAmount %></dd></div>
            <div><dt>Loan term</dt><dd id="confirmedTerm"><%: SavedLoan.TermMonths %> months</dd></div>
            <div><dt>Status</dt><dd id="confirmedStatus"><%: SavedLoan.Status %></dd></div>
        </dl>
        <h3>Applicant details</h3>
        <p>Use fictional data only. Example practice SSN: 000-00-1234.</p>
        <form id="applicantDetailsForm" method="post" action="LoanConfirmation.aspx?id=<%: SavedLoan.Id %>">
            <div class="fields">
                <label>Practice SSN<input id="applicantSsn" name="applicantSsn" type="text" required maxlength="11" pattern="000-00-[0-9]{4}" placeholder="000-00-1234" autocomplete="off" /></label>
                <label>Age<input id="applicantAge" name="applicantAge" type="number" min="18" max="120" step="1" required value="<%: ApplicantAge %>" /></label>
                <label>Employment status<select id="employmentStatus" name="employmentStatus" required>
                    <option value="">Select a status</option>
                    <% foreach (var status in EmploymentOptions) { %>
                    <option<%= EmploymentStatus == status ? " selected" : "" %>><%: status %></option>
                    <% } %>
                </select></label>
                <label>Annual income (?)<input id="annualIncome" name="annualIncome" type="number" min="0" max="10000000" step="0.01" required value="<%: AnnualIncome %>" /></label>
            </div>
            <button type="submit" id="saveApplicantDetails">Save applicant details</button>
        </form>
        <p id="applicantDetailsMessage" role="status"><%: ApplicantDetailsMessage %></p>
        <% if (MaskedSsn != null) { %>
        <p>Saved practice SSN: <span id="maskedApplicantSsn"><%: MaskedSsn %></span></p>
        <% } %>
        <% } %>
        <p><a id="backToDashboard" href="Default.aspx">Back to dashboard</a></p>
    </section>
</main>

</body>
</html>
