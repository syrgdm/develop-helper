# Set JAVA_HOME environment variable
$env:JAVA_HOME='D:\koal\workspace\env\jdk\jdk-21.0.9'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"

# Output current Java version to verify environment variable setup
echo "Current Java version:"
java -version

echo "Current Gradle version:"
& 'D:\koal\workspace\env\gradle\gradle-8.8-bin\gradle-8.8\bin\gradle.bat' --version