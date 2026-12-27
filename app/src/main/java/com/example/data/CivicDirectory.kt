package com.example.data

object CivicDirectory {
    const val ADMIN_EMAIL = "surajmahato7059@gmail.com"
    const val SLA_HOURS = 29L
    const val SLA_MILLIS = SLA_HOURS * 3600L * 1000L
    const val REWARD_AMOUNT_INR = 1000L

    val indianStatesAndUTs: List<String> = listOf(
        "Andhra Pradesh",
        "Arunachal Pradesh",
        "Assam",
        "Bihar",
        "Chhattisgarh",
        "Goa",
        "Gujarat",
        "Haryana",
        "Himachal Pradesh",
        "Jharkhand",
        "Karnataka",
        "Kerala",
        "Madhya Pradesh",
        "Maharashtra",
        "Manipur",
        "Meghalaya",
        "Mizoram",
        "Nagaland",
        "Odisha",
        "Punjab",
        "Rajasthan",
        "Sikkim",
        "Tamil Nadu",
        "Telangana",
        "Tripura",
        "Uttar Pradesh",
        "Uttarakhand",
        "West Bengal",
        "Andaman & Nicobar Islands",
        "Chandigarh",
        "Dadra & Nagar Haveli and Daman & Diu",
        "Delhi (NCT)",
        "Jammu & Kashmir",
        "Ladakh",
        "Lakshadweep",
        "Puducherry",
    )

    val govtDepartments: List<String> = listOf(
        "Roads & PWD",
        "Electricity & Power",
        "Water Supply & Jal Board",
        "Sanitation & Municipal Corp.",
        "Health & Hospitals",
        "Education & Schools",
        "Police & Public Safety",
        "Railways & Transport",
        "Ration & Food Supply",
        "Revenue & Land Records",
        "Agriculture & Rural Dev.",
        "Housing & Urban Affairs",
    )

    val privateCategories: List<String> = listOf(
        "Telecom & Broadband",
        "Banking & FinTech",
        "E-Commerce & Delivery",
        "Private Electricity Discom",
        "Insurance & Healthcare",
        "Private Builder / Real Estate",
        "Cab & Travel Services",
        "Consumer Electronics & Warranty",
    )

    val allDepartments: List<String> = govtDepartments + privateCategories

    val helplines: List<HelplineEntry> = listOf(
        HelplineEntry(
            titleEn = "Sarkari Kaam Civic Desk",
            titleHi = "सरकारी काम जन सेवा डेस्क",
            number = "1800112929",
            noteEn = "24×7 Toll-Free • 29h inquiry tracking",
            noteHi = "24×7 निःशुल्क • 29 घंटे जांच सहायता",
        ),
        HelplineEntry(
            titleEn = "National Emergency Helpline",
            titleHi = "राष्ट्रीय आपातकालीन सेवा",
            number = "112",
            noteEn = "Police, Fire & Ambulance (All India)",
            noteHi = "पुलिस, दमकल और एम्बुलेंस (अखिल भारतीय)",
        ),
        HelplineEntry(
            titleEn = "Doorstep Citizen Service",
            titleHi = "जन सुनवाई हेल्पलाइन",
            number = "1076",
            noteEn = "Public grievance registration desk",
            noteHi = "सरकारी शिकायत दर्ज केंद्र",
        ),
        HelplineEntry(
            titleEn = "Women Safety Helpline",
            titleHi = "महिला सुरक्षा हेल्पलाइन",
            number = "181",
            noteEn = "24×7 support & escalation",
            noteHi = "24×7 सहायता व त्वरित कार्रवाई",
        ),
        HelplineEntry(
            titleEn = "Railway Grievance (RailMadad)",
            titleHi = "रेल मदद शिकायत सेवा",
            number = "139",
            noteEn = "Train, station & safety complaints",
            noteHi = "रेल, स्टेशन व सुरक्षा शिकायतें",
        ),
        HelplineEntry(
            titleEn = "National Consumer Helpline",
            titleHi = "राष्ट्रीय उपभोक्ता हेल्पलाइन (प्राइवेट कंपनी)",
            number = "1915",
            noteEn = "Complaints against private companies",
            noteHi = "प्राइवेट कंपनियों के विरुद्ध शिकायत",
        ),
    )

    val ministers: List<MinisterContact> = listOf(
        MinisterContact(
            id = "min_pmo",
            name = "PMO Public Grievance Cell",
            portfolioEn = "Prime Minister's Office — National Escalation",
            portfolioHi = "प्रधानमंत्री कार्यालय — राष्ट्रीय स्तर शिकायत",
            department = "PMO Portal",
            state = "All India",
            email = "connect@mygov.nic.in",
            helplinePhone = "01123012312",
            videoRoomUrl = "https://pgportal.gov.in",
            officers = listOf(
                DepartmentOfficer(
                    name = "Director, Public Grievances",
                    designation = "Joint Secretary (CPGRAMS)",
                    designationHi = "संयुक्त सचिव (लोक शिकायत)",
                    email = "dir.pg@gov.in",
                    phone = "01123401420",
                ),
                DepartmentOfficer(
                    name = "Nodal Monitoring Officer",
                    designation = "29-Hour Inquiry Cell",
                    designationHi = "29 घंटे जांच मॉनिटरिंग अधिकारी",
                    email = "inquiry29h@gov.in",
                    phone = "01123401455",
                ),
            ),
        ),
        MinisterContact(
            id = "min_roads",
            name = "Ministry of Road Transport & Highways",
            portfolioEn = "Roads, Bridges & National Highways",
            portfolioHi = "सड़क परिवहन व राजमार्ग मंत्रालय",
            department = "Roads & PWD",
            state = "All India",
            email = "off-morth@gov.in",
            helplinePhone = "1033",
            videoRoomUrl = "https://morth.nic.in",
            officers = listOf(
                DepartmentOfficer(
                    name = "Chief Engineer (NH)",
                    designation = "Chief Engineer, Maintenance",
                    designationHi = "मुख्य अभियंता (रखरखाव)",
                    email = "ce.nh@morth.gov.in",
                    phone = "01123718560",
                ),
                DepartmentOfficer(
                    name = "PWD Zonal Officer",
                    designation = "Executive Engineer (Roads)",
                    designationHi = "कार्यपालक अभियंता (सड़क)",
                    email = "ee.pwd@state.gov.in",
                    phone = "1800112929",
                ),
            ),
        ),
        MinisterContact(
            id = "min_power",
            name = "Ministry of Power & Discom Oversight",
            portfolioEn = "Electricity, Grid & Rural Electrification",
            portfolioHi = "ऊर्जा व विद्युत विभाग मंत्रालय",
            department = "Electricity & Power",
            state = "All India",
            email = "mop-grievance@gov.in",
            helplinePhone = "1912",
            videoRoomUrl = "https://powermin.gov.in",
            officers = listOf(
                DepartmentOfficer(
                    name = "Distribution Vigilance Officer",
                    designation = "Superintending Engineer",
                    designationHi = "अधीक्षण अभियंता (विद्युत)",
                    email = "se.power@gov.in",
                    phone = "1912",
                ),
                DepartmentOfficer(
                    name = "Discom Consumer Ombudsman",
                    designation = "Private Discom Escalation",
                    designationHi = "निजी बिजली कंपनी शिकायत अधिकारी",
                    email = "ombudsman@power.gov.in",
                    phone = "1800112929",
                ),
            ),
        ),
        MinisterContact(
            id = "min_water",
            name = "Ministry of Jal Shakti",
            portfolioEn = "Drinking Water, Pipelines & Sanitation",
            portfolioHi = "जल शक्ति व स्वच्छता मंत्रालय",
            department = "Water Supply & Jal Board",
            state = "All India",
            email = "grievance-ddws@gov.in",
            helplinePhone = "1800111818",
            videoRoomUrl = "https://jalshakti-ddws.gov.in",
            officers = listOf(
                DepartmentOfficer(
                    name = "Jal Mission Nodal Officer",
                    designation = "Executive Engineer (Water)",
                    designationHi = "कार्यपालक अभियंता (जल)",
                    email = "nodal.jal@gov.in",
                    phone = "1800111818",
                ),
                DepartmentOfficer(
                    name = "Sanitation Inspector General",
                    designation = "Municipal Oversight Lead",
                    designationHi = "नगर स्वच्छता निरीक्षक",
                    email = "sanitation@urban.gov.in",
                    phone = "1969",
                ),
            ),
        ),
        MinisterContact(
            id = "min_health",
            name = "Ministry of Health & Family Welfare",
            portfolioEn = "Hospitals, Clinics & Medicines",
            portfolioHi = "स्वास्थ्य व परिवार कल्याण मंत्रालय",
            department = "Health & Hospitals",
            state = "All India",
            email = "mohfw.grievance@gov.in",
            helplinePhone = "104",
            videoRoomUrl = "https://mohfw.gov.in",
            officers = listOf(
                DepartmentOfficer(
                    name = "Chief Medical Superintendent",
                    designation = "District Hospital Nodal",
                    designationHi = "मुख्य चिकित्सा अधीक्षक",
                    email = "cms.district@health.gov.in",
                    phone = "104",
                ),
            ),
        ),
        MinisterContact(
            id = "min_consumer",
            name = "Ministry of Consumer Affairs",
            portfolioEn = "Private Companies, Banking & Telecom Complaints",
            portfolioHi = "उपभोक्ता मामले (प्राइवेट कंपनी निगरानी)",
            department = "Telecom & Broadband",
            state = "All India",
            email = "ca-grievance@gov.in",
            helplinePhone = "1915",
            videoRoomUrl = "https://consumerhelpline.gov.in",
            officers = listOf(
                DepartmentOfficer(
                    name = "Consumer Redressal Commissioner",
                    designation = "Private Sector Nodal Officer",
                    designationHi = "निजी क्षेत्र निवारण अधिकारी",
                    email = "redressal@consumeraffairs.gov.in",
                    phone = "1915",
                ),
            ),
        ),
    )

    fun defaultOfficerFor(sector: Sector, department: String, level: EscalationLevel): String {
        if (level != EscalationLevel.DEPARTMENT) return level.defaultOfficer
        return when {
            sector == Sector.PRIVATE -> "$department Grievance Officer"
            else -> "$department Nodal Officer"
        }
    }
}
