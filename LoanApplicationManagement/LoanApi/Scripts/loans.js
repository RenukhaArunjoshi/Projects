"use strict";
const api = new URL("api/loans", document.baseURI).href;
const $ = id => document.getElementById(id);
const form = $("loanForm");
let loans = [], editing = null, busy = false, loaded = false;
const money = new Intl.NumberFormat("en-LU", { style: "currency", currency: "EUR" });

function notify(message, error = false) {
    $("message").textContent = message;
    $("message").className = error ? "error" : "";
    $("message").hidden = false;
}
async function request(method, id, data) {
    const options = { method, headers: { Accept: "application/json" } };
    if (data) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(data);
    }
    const response = await fetch(api + (id === null ? "" : "/" + id), options);
    const body = await response.json().catch(() => null);
    if (!response.ok) {
        const validation = body && body.ModelState ? Object.values(body.ModelState).flat().join(" ") : "";
        throw new Error(validation || (response.status === 500
            ? "Server error. Check that LocalDB is running and Database/Setup.sql has been executed."
            : (body && body.Message) || "Request failed: HTTP " + response.status));
    }
    return body;
}
function setBusy(value) {
    busy = value;
    $("save").disabled = value;
    $("refresh").disabled = value;
    $("cancel").disabled = value;
    document.querySelectorAll(".row-actions button").forEach(b => b.disabled = value);
}
function cell(row, value) {
    const td = row.insertCell();
    td.textContent = value;
    return td;
}
function empty(text) {
    const row = $("records").insertRow();
    cell(row, text).colSpan = 6;
}
function render() {
    $("total").textContent = loaded ? loans.length : "-";
    ["Approved", "Pending", "Rejected"].forEach(s => {
        $(s.toLowerCase()).textContent = loaded ? loans.filter(l => l.Status === s).length : "-";
    });
    const query = $("search").value.trim().toLowerCase();
    const status = $("filter").value;
    const visible = loans.filter(l => (!status || l.Status === status) &&
        (l.CustomerName + " " + l.Email).toLowerCase().includes(query));
    $("records").replaceChildren();
    $("count").textContent = loaded ? visible.length + " of " + loans.length + " applications" : "Records unavailable";
    if (!visible.length) empty(loaded ? "No matching applications." : "Unable to load records. Use Refresh records to retry.");
    visible.forEach(loan => {
        const row = $("records").insertRow();
        cell(row, loan.Id);
        const customer = cell(row, loan.CustomerName);
        const email = document.createElement("small");
        email.textContent = loan.Email;
        customer.append(email);
        cell(row, money.format(loan.Amount));
        cell(row, loan.TermMonths + " months");
        const badge = document.createElement("span");
        badge.className = "badge " + loan.Status.toLowerCase();
        badge.textContent = loan.Status;
        cell(row, "").append(badge);
        const actions = cell(row, "");
        actions.className = "row-actions";
        [["Edit", "secondary", () => edit(loan.Id)], ["Delete", "danger", () => remove(loan.Id)]].forEach(([label, css, handler]) => {
            const button = document.createElement("button");
            button.type = "button";
            button.className = css;
            button.textContent = label;
            button.disabled = busy;
            button.setAttribute("aria-label", label + " loan " + loan.Id);
            button.addEventListener("click", handler);
            actions.append(button);
        });
    });
}
async function load() {
    try {
        loans = await request("GET", null);
        loaded = true;
        render();
        return true;
    } catch (e) {
        loans = []; loaded = false; render();
        notify(e.message, true);
        return false;
    }
}
function reset() {
    editing = null;
    form.reset();
    $("formTitle").textContent = "New loan application";
    $("save").textContent = "Submit application";
    $("cancel").hidden = true;
}
async function edit(id) {
    if (busy) return;
    setBusy(true);
    try {
        const loan = await request("GET", id);
        editing = id;
        $("customerName").value = loan.CustomerName;
        $("email").value = loan.Email;
        $("amount").value = loan.Amount;
        $("term").value = loan.TermMonths;
        $("status").value = loan.Status;
        $("formTitle").textContent = "Edit loan #" + id;
        $("save").textContent = "Save changes";
        $("cancel").hidden = false;
        $("customerName").focus();
    } catch (e) { notify(e.message, true); }
    finally { setBusy(false); }
}
async function remove(id) {
    if (busy || !confirm("Delete loan #" + id + "? This cannot be undone.")) return;
    setBusy(true);
    try {
        await request("DELETE", id);
        if (editing === id) reset();
        if (await load()) notify("Loan deleted successfully.");
        else notify("Loan deleted, but records could not be refreshed.", true);
    } catch (e) { notify(e.message, true); }
    finally { setBusy(false); }
}
form.addEventListener("submit", async event => {
    event.preventDefault();
    if (busy || !form.reportValidity()) return;
    const data = { CustomerName: $("customerName").value.trim(), Email: $("email").value.trim(),
        Amount: Number($("amount").value), TermMonths: Number($("term").value), Status: $("status").value };
    if (!data.CustomerName) { notify("Customer name is required.", true); return; }
    const updating = editing !== null;
    setBusy(true);
    try {
        const result = await request(updating ? "PUT" : "POST", editing, data);
        if (!updating) {
            if (!result || !Number.isInteger(result.Id) || result.Id <= 0) {
                reset();
                if (await load()) notify("Loan saved, but the confirmation page could not be opened.", true);
                else notify("Loan saved, but confirmation and refresh failed. Check the dashboard before submitting again.", true);
                return;
            }
            window.location.assign("LoanConfirmation.aspx?id=" + result.Id);
            return;
        }
        reset();
        const success = "Loan updated successfully.";
        if (await load()) notify(success);
        else notify(success + " Records could not be refreshed.", true);
    } catch (e) { notify(e.message, true); }
    finally { setBusy(false); }
});
$("cancel").addEventListener("click", reset);
$("search").addEventListener("input", render);
$("filter").addEventListener("change", render);
$("refresh").addEventListener("click", async () => {
    if (busy) return;
    setBusy(true);
    try { if (await load()) notify("Records refreshed."); }
    finally { setBusy(false); }
});
setBusy(true);
load().finally(() => setBusy(false));
