# Profit Navigator 0.1.0
Compare 22 noncombat methods across six skills. Select a method to inspect costs and adjust your hourly pace.

## Development client
Install JDK 17 or 21 and put its bin folder on PATH. Run gradlew.bat test run on Windows or ./gradlew test run on macOS/Linux. The first build downloads Gradle and dependencies. The project uses RuneLite's example plugin template and tracks latest.release. For Jagex accounts see https://github.com/runelite/plugin-hub#creating-new-plugins for developer login guidance. Never share login tokens.
Enable Profit Navigator in the development client's plugins list if needed. Click the mint arrow sidebar icon. Open your bank to sync. Reopen it after switching worlds. No plugin data is sent to an external service.

## Reading estimates
Ranks 22 methods using real levels and world membership. Check tools, quests, location access and GE limits yourself. Ready counts refer to consumed supplies only. Skip missing inputs keeps gathering and recipes with at least one set. Bank data reflects the last observed bank and may be stale. Standard tradeable accounts only.
Net per item = GE guide sale price less estimated 2% tax (rounded down, capped at 5M) and the value of all materials, including owned stock. Extra GP estimates the supplies missing for one hour. Actual fills vary. No travel or equipment costs included. Default hourly speeds are illustrative. Click Set items per hour to enter your own measured rate for this session.
Compiled separately against RuneLite 1.13.10 and tested with eight JUnit tests. Live account integration remains untested.
