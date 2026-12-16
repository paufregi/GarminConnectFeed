1. Create a secondary RENPHO account
   ◦ Log out in RENPHO Health (or use another device/emulator/web signup if available).
   ◦ Register a new account with a different email.
   ◦ Verify email/login works.
2. Add secondary as family from your primary account
   ◦ Log back into primary account in RENPHO Health.
   ◦ Go to family/member management.
   ◦ Invite/add the secondary account as a family member.
   ◦ Accept invite from the secondary account if required.
3. Confirm shared visibility
   ◦ In app, check the secondary account can see primary-linked profile/member entries.
   ◦ Ensure primary profile measurements are visible to family members.
4. Use secondary credentials in this project
   ◦ In local.properties, set:
   ▪ renpho.username=<secondary email>
   ▪ renpho.password=<secondary password>
   ◦ Keep existing app version/platform/encryption settings.
5. Generate/verify API access
   ◦ Run: ./scripts/generate-renpho-fixtures.sh
   ◦ Confirm outputs include:
   ▪ queryFamilyMemberList.json (primary user should appear)
   ▪ getDeviceInfo.json (table/userIds include target user)
6. Pick correct target profile for sync
   ◦ Use the primary user ID from family/device info.
   ◦ Use that user’s tableName from getDeviceInfo when calling measurements.
7. Operational note
   ◦ Keep phone logged into primary account.
   ◦ Use this project with secondary account only, so sessions don’t kick your phone out.