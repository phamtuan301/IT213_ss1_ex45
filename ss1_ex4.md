Windows CMD
set OPENROUTER_API_KEY=your-api-key
gradlew bootRun --args="--spring.profiles.active=cloud"
Windows PowerShell
$env:OPENROUTER_API_KEY="your-api-key"
.\gradlew bootRun --args="--spring.profiles.active=cloud"

Khi đó profile được override từ:

spring.profiles.active=local

thành:

cloud

và luồng sẽ là:

CLI
↓
cloud profile
↓
application-cloud.properties
↓
OpenAI Starter
↓
OpenRouter
↓
google/gemini-2.5-flash