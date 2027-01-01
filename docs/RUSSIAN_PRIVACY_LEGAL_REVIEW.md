# FrostReady — Russian Privacy and Personal-Data Legal Review

**Review date:** 1 January 2027  
**Application:** FrostReady, `com.frostready.app`, version 1.0.0 / versionCode 1  
**Reviewed baseline:** PR #42 documentation branch based on main `c94def9b86c75e5c899c67df10d9d9cb3fc30966`  
**Reviewer:** ChatGPT (AI legal-risk and privacy-document review)  
**Human reviewer:** Publisher / app owner

## 1. Scope and status

This is the substantive Russian privacy and personal-data legal-risk review requested by the publisher. The intended human review is the publisher's review; this workflow does not require a separate external-counsel sign-off, and none is represented as having occurred.

**Outcome: TECHNICAL PRIVACY REVIEW — PASS WITH LEGAL DISCLOSURES; RUSSIAN-LAW RISK REVIEW — CONDITIONAL / OWNER DECISIONS REQUIRED.**

This is an AI-assisted research and document review, not a formal legal opinion, representation before Roskomnadzor, or a guarantee of compliance. It identifies the strongest reading of the published law and the unresolved facts. It must not be converted into a claim that a regulator has approved FrostReady.

## 2. Verified product facts relevant to the legal assessment

The reviewed v1.0.0 source and documentation describe:

- no account, publisher-operated backend, cloud sync, analytics, advertising, telemetry, crash-reporting SDK or `INTERNET` permission;
- user-created tasks, supplies, maintenance records and free-text notes stored in app-private SQLite;
- a local activity log capped at 200 records;
- private preferences and reminder state;
- local reminders only;
- Android automatic backup disabled;
- user-initiated JSON backup creation/opening through `ACTION_CREATE_DOCUMENT` and `ACTION_OPEN_DOCUMENT`;
- optional user-initiated sharing of the exported backup through Android `ACTION_SEND`;
- SQLite and exported JSON are not separately encrypted by FrostReady;
- free-text fields can contain personal data if a user chooses to enter it, including information about another person.

The product does not give the publisher remote access to the app database. That is an important risk-reducing technical fact, but it does not by itself settle the statutory definition of an operator.

## 3. Applicable Russian-law framework reviewed

### 3.1 Article 1 — territorial scope and household-use exception

Article 1(1) covers personal-data processing by natural persons and organisations using automation. Article 1(1.1) specifically extends the law to processing of Russian citizens' personal data by foreign legal entities or foreign natural persons where that processing is based on a contract to which a Russian citizen is a party, another agreement between the foreign person/entity and a Russian citizen, or the Russian citizen's consent to processing. Article 1(2)(1) excludes processing by individuals exclusively for personal and family needs where other data subjects' rights are not infringed.

**Assessment:** The publisher's legal residence/nationality has not been independently established in this review. If the publisher is a foreign natural person, Article 1(1.1) is directly relevant. The repository tree reviewed contains no separate Terms of Use/EULA or dedicated personal-data consent artifact. That is not enough to conclude Article 1(1.1) is inapplicable: the actual RuStore distribution relationship, any click-through terms, licence, store terms and user-facing notices must be considered. Conversely, do not assume that merely being available in RuStore conclusively establishes the required contract or consent. The personal/household exception may be relevant to an individual user's own private use, but it does not automatically exempt the app publisher or software author. The publisher must first confirm the relevant legal residence/status and identify the actual user-facing distribution agreement, if any. The territorial-scope conclusion therefore remains fact-dependent and is an owner decision; do not make an unqualified statement that 152-FZ either certainly applies or certainly does not apply.

### 3.2 Federal Law No. 152-FZ, Article 3 — operator

The statutory definition includes a natural person as well as an organisation where that person independently or jointly organises and/or performs personal-data processing and determines its purposes, data composition and operations.

**Assessment:** The publisher determines the app's intended purposes, fields, storage model and processing operations through the product design. A user chooses which records to enter and controls the device, but those facts do not automatically make the publisher a non-operator. The conservative compliance position is to treat the publisher as a *potential operator* for personal data processed by the app until the precise legal relationship and territorial scope are resolved. The app's offline architecture is evidence, not an automatic statutory exemption.

### 3.3 Article 22 — Roskomnadzor notification

Article 22(1) states the general rule: an operator must notify the authorised body before beginning personal-data processing unless an exception in Article 22(2) applies. The currently published text shows that several former exceptions were repealed; the remaining exceptions include certain state information systems, processing exclusively without automation, and a narrow transport-security case.

**Assessment:** FrostReady's database and software processing are automated. The exception for processing exclusively without automation is therefore not a sound basis for exemption. No other exception is established by the product facts reviewed. If the publisher is an operator within the law's territorial scope, the conservative position is that notification may be required unless the publisher can identify and substantiate a specific applicable exception. Do not state that “offline”, “local-only” or “no server” means no notification is required.

### 3.4 Article 18(5) — localisation

Article 18(5) restricts specified operations using databases located outside Russia when collecting personal data of Russian citizens, subject to statutory exceptions. Federal Law No. 459-FZ of 28 December 2026 added an exception for cases established by presidential decrees; this does not create a general exemption for foreign publishers or offline applications.

**Assessment:** The reviewed FrostReady build has no publisher-operated remote database. The app's primary database is on the user's device, so the reviewed architecture does not show a publisher-side foreign database receiving records. This is favourable evidence, but it is not a universal localisation conclusion for every user/device location or for files that users voluntarily pass to third-party applications. FrostReady should not claim that user-selected external apps/cloud destinations are controlled by the publisher. No presidential-decree exception is assumed or relied upon.

### 3.5 Article 9 — consent and legal basis

Where consent is used as the legal basis, Article 9 requires consent to be freely given, by the subject's own will and in their own interest, and to be specific, substantive, informed, conscious and unambiguous. It must be recorded in a form that can be evidenced and, where applicable, separate from other information/documents.

**Assessment:** A user typing a note, installing the app, or seeing a privacy policy should not automatically be described as a separate, evidenced consent to every processing operation. The reviewed app does not appear to have a dedicated, separately recorded personal-data consent flow. Do not assert “consent” as the legal basis unless the publisher deliberately implements and evidences a legally adequate mechanism or identifies another applicable Article 6 basis. The actual basis must match the publisher's role and the data subjects involved.

### 3.6 Articles 14 and 18.1 — rights, transparency and policy

Article 14 provides rights to obtain information about processing and to request correction, blocking or destruction in the circumstances specified by law. The current text provides a 10-working-day response period for the information described in Article 14(7), with a possible reasoned extension of no more than five working days. Article 18.1 requires an operator to adopt appropriate organisational/technical measures and make its policy and information about safeguards freely accessible; network-based collection triggers additional online publication requirements.

**Assessment:** The Russian policy explains local controls and gives a privacy email, but it does not clearly explain how a data subject can submit a rights request, what the publisher can/cannot access, or how a request is handled. It also does not provide a postal/business address for the publisher. Add an accurate request procedure and the publisher's appropriate service address if the publisher is treated as operator. Do not invent an address or imply that the publisher can remotely inspect/delete an on-device database.

## 4. Russian policy review — findings

### Strengths confirmed

- Identifies the app, package, version, publisher and privacy contact.
- Lists the local records, preferences, activity log and reminder state.
- Discloses free-text fields may contain personal/sensitive information voluntarily entered by users.
- Describes on-device purposes and the absence of automatic network transmission.
- Describes permissions and local reminders.
- Clearly discloses the user-initiated export, optional third-party share, unencrypted JSON, lack of separate SQLite encryption and limits on deleting exported copies.
- Describes local retention/deletion and disabled Android backup.
- Separates privacy contact from developer-support contact.

### Required corrections before treating the policy as final

1. **Rights-request process:** Add a concise Russian-language procedure for access/information, correction, blocking and deletion requests, directed to the privacy email. Explain that FrostReady has no remote access to a user's local database; users can inspect/export/delete records on-device, and the publisher cannot delete copies already exported to other apps. Do not invite users to email unencrypted backups or unnecessary sensitive data.
2. **Publisher address / operator particulars:** The current policy lists an email, phone and profile URL, but no postal/business address. If the publisher is an operator, this is an important transparency gap. The address must be supplied and verified by the publisher; do not fabricate one.
3. **Legal basis:** The policy lists purposes but does not identify a legal basis. Do not insert a generic “consent” statement without deciding the actual Article 6 basis and ensuring the app's user journey supports it.
4. **Third-party / cross-border boundary:** The policy correctly says the user chooses a recipient and FrostReady does not automatically send the backup. Clarify that the receiving application may process the file under its own terms, potentially outside Russia, and that FrostReady does not select or control that processing. Do not claim that FrostReady itself performs a cross-border transfer on the facts reviewed.
5. **No liability-shifting:** The statement that users are responsible for what they enter and for protecting their device is useful guidance, but must not be presented as removing any non-waivable obligations of a publisher/operator.

The existing policy is materially honest about the product architecture. I do **not** recommend changing the app configuration, permissions, storage model or release build as part of this legal-document review.

## 5. RuStore User Data Safety assessment

The official RuStore taxonomy defines **Files and docs** as user files/documents or information about those files/documents. FrostReady creates a user-selected JSON backup and opens a user-selected backup via Android Storage Access Framework. The conservative declaration is therefore:

| RuStore category | Recommendation | Reason |
|---|---|---|
| Other user-generated content | YES | Tasks, supplies, maintenance entries and free-text notes |
| App activity → App interactions | YES | Local add/edit/complete/delete activity log |
| Files and docs | YES | User-selected JSON backup document creation and opening |
| In-app search history | NO | No persistent search-history store documented |
| Dedicated location, contacts, photos/video, audio, financial or health fields | NO | No dedicated fields or corresponding permission/data flow documented |

The JSON payload's contents and the file/document operation are distinct aspects of the same user-controlled backup flow. This is not broad storage access, directory enumeration or background scanning. The exact live Console labels must still be checked when entering the declaration.

For sharing, answer according to the actual Console question: no automatic publisher transmission; the user may explicitly pass an exported backup to an app they select. Do not answer “never shared” if the Console's definition includes this user-initiated transfer.

## 6. Recommended publisher decisions

These are the remaining human-review decisions, not tasks assigned to external counsel:

1. Decide the Article 1 territorial-scope position using the actual RuStore distribution agreement, any store/user licence terms and any user consent wording. The repository contains no separate EULA or dedicated consent artifact; do not infer one exists.
2. Confirm the publisher's full legal/service address for publication where required. Do not publish a fabricated or guessed address.
3. Decide whether to adopt the conservative position that the publisher is an operator for app-mediated processing. On the product facts, this is the safer assumption than asserting that the publisher is categorically outside the definition.
4. If treated as an operator, check the Roskomnadzor operator register and determine whether a notification has already been filed; if not, do not assume an exemption solely because the app is offline. The notification's required fields include purposes, legal grounds, data categories, operations, methods, safeguards, start/stop conditions, cross-border status and database location.
5. Identify the actual Article 6 legal basis for any personal data processed by the publisher/app. Do not claim separate consent unless the product has an adequate, evidenced consent flow.
6. Approve the revised rights-request and third-party-share wording before the public policy URL is entered in RuStore Console.

## 7. Review disposition

| Gate | Status |
|---|---|
| Source/data-flow consistency review | PASS WITH DISCLOSURES |
| RuStore category mapping | PASS — three categories recommended |
| Russian statutory research and risk assessment | COMPLETED by ChatGPT; limitations stated |
| Russian public policy final wording | NEEDS targeted edits listed in §4 |
| Publisher address and legal-basis decision | PENDING — owner confirmation |
| Operator / Roskomnadzor notification decision | PENDING — owner confirmation |
| Human review | PENDING — publisher |
| RuStore Console declaration | PENDING — publisher account action |
| Public logged-out policy URL verification | PENDING |
| Moderation / publication | NOT SUBMITTED |

**Release posture: HOLD for privacy/legal publication gates.** This is not because a separate lawyer's signature is required by this project workflow. It is because the publisher's address, operator position, legal basis and rights-request wording must be made accurate before the policy and declaration are published.

## 8. Primary references reviewed

- Federal Law No. 152-FZ, Article 1 (territorial scope and personal/household exception): https://www.consultant.ru/document/cons_doc_LAW_61801/d44bdb356e6a691d0c72fef05ed16f68af0af9eb/
- Federal Law No. 152-FZ, Article 3 (operator definition): https://www.consultant.ru/document/cons_doc_LAW_61801/4f41fe599ce341751e4e34dc50a4b676674c1416/
- Federal Law No. 152-FZ, Article 5 (principles of processing): https://www.consultant.ru/document/cons_doc_LAW_61801/96fbc469f91f57235cc842a85e0516a99f23dc85/
- Federal Law No. 152-FZ, Article 6 (conditions/legal bases for processing): https://www.consultant.ru/document/cons_doc_LAW_61801/315f051396c88f1e4f827ba3f2ae313d999a1873/
- Federal Law No. 152-FZ, Article 9 (consent): https://www.consultant.ru/document/cons_doc_LAW_61801/6c94959bc017ac80140621762d2ac59f6006b08c/
- Federal Law No. 152-FZ, Article 14 (data-subject access and rights): https://www.consultant.ru/document/Cons_doc_LAW_61801/34585db685164ddd73440bf08348903bff6715aa/
- Federal Law No. 152-FZ, Article 18 (collection and localisation): https://www.consultant.ru/document/cons_doc_LAW_61801/cbf4e15b7c330f9372e876cdf2bc928bad7950ef/
- Federal Law No. 152-FZ, Article 18.1 (operator measures and policy publication): https://www.consultant.ru/document/cons_doc_LAW_61801/eeeebe22bf738fd65bb66b95cc278911ae2525ee/
- Federal Law No. 152-FZ, Article 22 (notification and exceptions): https://www.consultant.ru/document/cons_doc_LAW_61801/d996966e22e1320c9de1ab82d9f6be12c3d9d765/
- Federal Law No. 459-FZ of 28 December 2026, Article 4 (amendment to Article 18(5)): https://www.consultant.ru/document/cons_doc_LAW_553087/ad890e68b83c920baeae9bb9fdc9b94feb1af0ad/
- RuStore — Data types and categories: https://www.rustore.ru/help/en/developers/publishing-and-verifying-apps/app-publication/new-version-app/declare-app-permissions/data-categories
