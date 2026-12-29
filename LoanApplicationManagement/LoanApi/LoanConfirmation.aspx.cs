using System;
using System.Text.RegularExpressions;
using System.Globalization;
using System.Web.UI;
using LoanApi.Data;
using LoanApi.Models;

namespace LoanApi
{
    public partial class LoanConfirmation : Page
    {
        protected LoanApplication SavedLoan { get; private set; }
        protected string ConfirmationMessage { get; private set; }
        protected string FormattedAmount => SavedLoan.Amount.ToString("C", CultureInfo.GetCultureInfo("fr-LU"));

        protected static readonly string[] EmploymentOptions = { "Employed", "Self-employed", "Unemployed", "Retired" };
        protected string ApplicantAge { get; private set; }
        protected string EmploymentStatus { get; private set; }
        protected string AnnualIncome { get; private set; }
        protected string MaskedSsn { get; private set; }
        protected string ApplicantDetailsMessage { get; private set; }

        protected override void OnLoad(EventArgs e)
        {
            base.OnLoad(e);
            Response.Cache.SetNoStore();

            int id;
            if (!int.TryParse(Request.QueryString["id"], NumberStyles.None, CultureInfo.InvariantCulture, out id) || id <= 0)
            {
                ShowError(400, "A valid loan ID is required.");
                return;
            }

            try
            {
                SavedLoan = new LoanRepository().Get(id);
                if (SavedLoan == null)
                {
                    ShowError(404, "Loan application not found.");
                    return;
                }

                ConfirmationMessage = "Loan application submitted successfully.";
                LoadApplicantDetails(id);
            }
            catch (Exception ex)
            {
                System.Diagnostics.Trace.TraceError("Could not load loan confirmation: {0}", ex);
                ShowError(500, "Unable to load loan details. Try refreshing the page.");
            }
        }

        private void LoadApplicantDetails(int id)
        {
            string key = "LoanApplicantDetails:" + id;
            var saved = Session[key] as string[];

            if (Request.HttpMethod == "POST")
            {
                string ssn = Request.Form["applicantSsn"] ?? "";
                ApplicantAge = Request.Form["applicantAge"];
                EmploymentStatus = Request.Form["employmentStatus"];
                AnnualIncome = Request.Form["annualIncome"];

                int age;
                decimal income;
                if (!Regex.IsMatch(ssn, @"\A000-00-[0-9]{4}\z"))
                    ApplicantDetailsMessage = "Enter a fictional SSN in the format 000-00-1234.";
                else if (!int.TryParse(ApplicantAge, NumberStyles.None, CultureInfo.InvariantCulture, out age) || age < 18 || age > 120)
                    ApplicantDetailsMessage = "Enter an age from 18 to 120.";
                else if (Array.IndexOf(EmploymentOptions, EmploymentStatus) < 0)
                    ApplicantDetailsMessage = "Select an employment status.";
                else if (!decimal.TryParse(AnnualIncome, NumberStyles.AllowDecimalPoint, CultureInfo.InvariantCulture, out income)
                    || income < 0 || income > 10000000 || decimal.Round(income, 2) != income)
                    ApplicantDetailsMessage = "Enter an annual income from 0 to 10,000,000 with up to two decimal places.";
                else
                {
                    Session[key] = new[] { age.ToString(CultureInfo.InvariantCulture), EmploymentStatus,
                        income.ToString("0.##", CultureInfo.InvariantCulture), "***-**-" + ssn.Substring(7) };
                    Response.Redirect("LoanConfirmation.aspx?id=" + id, false);
                    Context.ApplicationInstance.CompleteRequest();
                    return;
                }

                Response.StatusCode = 400;
                Response.TrySkipIisCustomErrors = true;
                return;
            }

            if (saved == null) return;
            ApplicantAge = saved[0];
            EmploymentStatus = saved[1];
            AnnualIncome = saved[2];
            MaskedSsn = saved[3];
            ApplicantDetailsMessage = "Applicant details saved for this session.";
        }

        private void ShowError(int statusCode, string message)
        {
            Response.StatusCode = statusCode;
            Response.TrySkipIisCustomErrors = true;
            ConfirmationMessage = message;
        }
    }
}

