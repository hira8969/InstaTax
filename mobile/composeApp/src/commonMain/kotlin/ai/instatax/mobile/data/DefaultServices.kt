package ai.instatax.mobile.data

/**
 * Instant built-in compliance catalog shown immediately on mobile app launch,
 * then automatically enriched by live MongoDB data from Render API.
 */
object DefaultServices {
    val ITEMS: List<ServiceItem> = listOf(
        ServiceItem(
            slug = "private-limited-company",
            title = "Private Limited Company Registration",
            shortTitle = "Private Limited Company",
            category = "Start Business",
            badge = "MCA SPICe+ Online",
            shortDescription = "Launch a VC-ready corporate entity with limited liability, 2 DIN/DSC, MoA/AoA drafting, PAN & TAN.",
            fullDescription = "Incorporate 100% online under the Companies Act, 2013 with qualified CA & CS guidance from name reservation to Certificate of Incorporation.",
            timelineDisplay = "7–10 Days",
            timelineNote = "Subject to MCA CRC approval",
            packages = listOf(
                ServicePackage(id = "starter", tierLabel = "Essential", name = "Starter Incorporation"),
                ServicePackage(id = "growth", tierLabel = "Popular", name = "Startup Growth + GST", popular = true),
                ServicePackage(id = "complete", tierLabel = "Complete", name = "Annual ROC Bundle"),
            )
        ),
        ServiceItem(
            slug = "one-person-company",
            title = "One Person Company (OPC) Registration",
            shortTitle = "One Person Company",
            category = "Start Business",
            badge = "Solo Founder Shield",
            shortDescription = "Full single-owner corporate credibility and limited personal liability with 1 nominee.",
            fullDescription = "Ideal for solo founders looking to protect personal assets while retaining 100% shareholding control.",
            timelineDisplay = "7–10 Days",
            timelineNote = "MCA SPICe+ filing"
        ),
        ServiceItem(
            slug = "llp-registration",
            title = "Limited Liability Partnership (LLP)",
            shortTitle = "LLP Registration",
            category = "Start Business",
            badge = "FiLLiP Filing",
            shortDescription = "Combine partnership flexibility with limited liability and lighter annual MCA compliance.",
            fullDescription = "Best suited for agencies, consultancies, and co-founded professional practices.",
            timelineDisplay = "7–10 Days",
            timelineNote = "Includes LLP Deed review"
        ),
        ServiceItem(
            slug = "gst-registration",
            title = "GST Registration (GSTIN Allotment)",
            shortTitle = "GST Registration",
            category = "Tax & Compliance",
            badge = "15-Digit GSTIN",
            shortDescription = "Obtain your GSTIN smoothly for inter-state B2B billing, Amazon/Flipkart selling, and Input Tax Credit.",
            fullDescription = "Complete GST REG-01 filing, HSN/SAC mapping, and department query resolution handled online.",
            timelineDisplay = "3–7 Days",
            timelineNote = "ARN generated Day 1"
        ),
        ServiceItem(
            slug = "gst-return-filing",
            title = "Monthly & Quarterly GST Return Filing",
            shortTitle = "GST Return Filing",
            category = "Tax & Compliance",
            badge = "GSTR-1 & 3B",
            shortDescription = "Stay penalty-free with timely GSTR-1, GSTR-3B, and GSTR-2B ITC reconciliation.",
            fullDescription = "Dedicated GST return filing support preventing Section 50 interest or buyer ITC blocks.",
            timelineDisplay = "Monthly Cycle",
            timelineNote = "GSTR-1 & 3B"
        ),
        ServiceItem(
            slug = "trademark-registration",
            title = "Trademark Registration (Form TM-A)",
            shortTitle = "Trademark Registration",
            category = "IPR & Trademark",
            badge = "Same-Day ™ Filing",
            shortDescription = "Protect your brand name, logo, or slogan across India with public search and TM-A filing.",
            fullDescription = "Deep IP India clearance search across relevant Nice classes followed by prompt ™ filing.",
            timelineDisplay = "1–2 Days Filing",
            timelineNote = "Immediate ™ usage"
        ),
        ServiceItem(
            slug = "trademark-objection",
            title = "Reply to Trademark Objection",
            shortTitle = "Trademark Objection Reply",
            category = "IPR & Trademark",
            badge = "Sec 9 & 11 Defense",
            shortDescription = "Overcome Registry objections with reasoned attorney responses and user-affidavit evidence.",
            fullDescription = "File timely written replies within the 30-day statutory window to advance your mark to publication.",
            timelineDisplay = "3–5 Days",
            timelineNote = "Attorney-drafted reply"
        ),
        ServiceItem(
            slug = "annual-roc-tax-compliance",
            title = "Private Limited Annual ROC & Tax AMC",
            shortTitle = "Annual ROC Compliance",
            category = "Tax & Compliance",
            badge = "AOC-4, MGT-7 & ITR",
            shortDescription = "End-to-end annual MCA secretarial returns, board minutes, DIR-3 KYC, and corporate tax.",
            fullDescription = "Eliminate ₹100/day MCA penalties with scheduled annual statutory filings managed by CS & CA teams.",
            timelineDisplay = "Annual Retainer",
            timelineNote = "All-year compliance"
        ),
        ServiceItem(
            slug = "dir3-din-kyc",
            title = "Director DIR-3 DIN KYC Filing",
            shortTitle = "DIR-3 DIN KYC",
            category = "Tax & Compliance",
            badge = "Avoid ₹5,000 Penalty",
            shortDescription = "Verify director DIN credentials annually before September 30 or reactivate lapsed DINs.",
            fullDescription = "Fast web or e-form DIR-3 KYC submission verified by practising professionals.",
            timelineDisplay = "1–2 Days",
            timelineNote = "Same-day verification"
        ),
        ServiceItem(
            slug = "udyam-registration",
            title = "MSME / Udyam Registration",
            shortTitle = "MSME / Udyam Registration",
            category = "Registrations & Licenses",
            badge = "MSME Certificate",
            shortDescription = "Unlock collateral-free CGTMSE loans, tender EMD waivers, and 50% IP fee rebates.",
            fullDescription = "Instant government portal Udyam registration with accurate NIC 2008 activity mapping.",
            timelineDisplay = "1–2 Days",
            timelineNote = "Lifetime URN"
        ),
        ServiceItem(
            slug = "fssai-registration",
            title = "FSSAI Food License (Basic / State / Central)",
            shortTitle = "FSSAI Food License",
            category = "Registrations & Licenses",
            badge = "FoSCoS License",
            shortDescription = "Mandatory 14-digit FSSAI license for restaurants, cloud kitchens, packaged foods & D2C.",
            fullDescription = "Clean FoSCoS filing with food category selection, layout compliance guidance, and renewal tracking.",
            timelineDisplay = "5–15 Days",
            timelineNote = "Food authority review"
        ),
        ServiceItem(
            slug = "import-export-code",
            title = "DGFT Import Export Code (IEC)",
            shortTitle = "Import Export Code",
            category = "Registrations & Licenses",
            badge = "Lifetime DGFT IEC",
            shortDescription = "Mandatory 10-digit DGFT code for importing, exporting goods/SaaS, and customs clearance.",
            fullDescription = "Complete DGFT application alongside ICEGATE AD code port registration guidance.",
            timelineDisplay = "2–3 Days",
            timelineNote = "Instant e-IEC certificate"
        ),
        ServiceItem(
            slug = "iso-certification",
            title = "ISO 9001, 14001 & 27001 Certification",
            shortTitle = "ISO Certification",
            category = "Business Growth",
            badge = "IAF / Quality Standard",
            shortDescription = "Qualify for enterprise vendor procurement, PSU tenders, and international exports.",
            fullDescription = "Structured ISO audit readiness, documentation templates, and accredited certification.",
            timelineDisplay = "5–10 Days",
            timelineNote = "Digital certificate"
        ),
        ServiceItem(
            slug = "startup-india-registration",
            title = "DPIIT Startup India Recognition",
            shortTitle = "Startup India (DPIIT)",
            category = "Business Growth",
            badge = "Tax Holiday & IPR Rebate",
            shortDescription = "Obtain DPIIT certificate for 50%–80% IP fee rebates, GeM relaxations, and 80-IAC eligibility.",
            fullDescription = "Complete write-up, pitch brief review, and Startup India portal application.",
            timelineDisplay = "5–10 Days",
            timelineNote = "DPIIT evaluation"
        ),
        ServiceItem(
            slug = "section-8-company",
            title = "Section 8 NGO Company Registration",
            shortTitle = "Section 8 NGO Company",
            category = "Start Business",
            badge = "Non-Profit Incorporation",
            shortDescription = "Form a credible Section 8 non-profit ready for NITI Aayog Darpan, 12A/80G & CSR grants.",
            fullDescription = "INC-12 charitable license drafting, MoA/AoA, Certificate of Incorporation, PAN, and TAN.",
            timelineDisplay = "10–15 Days",
            timelineNote = "Central Govt license"
        ),
        ServiceItem(
            slug = "legal-agreements",
            title = "Founders, SHA, NDA & Commercial Agreements",
            shortTitle = "Legal & Agreements",
            category = "Legal & Agreements",
            badge = "Lawyer-Drafted Contracts",
            shortDescription = "Protect equity, team roles, and client contracts with custom Founders, SHA, NDA & MSA drafts.",
            fullDescription = "21 startup agreement frameworks plus custom lawyer-drafted commercial documents.",
            timelineDisplay = "2–4 Days",
            timelineNote = "Custom reviewed drafts"
        ),
    )
}

