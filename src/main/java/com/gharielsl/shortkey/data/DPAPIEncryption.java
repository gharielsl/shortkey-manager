package com.gharielsl.shortkey.data;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public class DPAPIEncryption {
    private static final String ENCRYPTED_PREFIX = "DPAPI:";

    public static String encrypt(String plaintext) {
        if (plaintext == null || plaintext.isEmpty()) return plaintext;
        try {
            String inputBase64 = java.util.Base64.getEncoder()
                    .encodeToString(plaintext.getBytes(StandardCharsets.UTF_8));

            String ps = String.join("\n",
                    "Add-Type -AssemblyName System.Security",
                    "$bytes  = [System.Convert]::FromBase64String('" + inputBase64 + "')",
                    "$enc    = [System.Security.Cryptography.ProtectedData]::Protect(",
                    "              $bytes, $null,",
                    "              [System.Security.Cryptography.DataProtectionScope]::CurrentUser)",
                    "[System.Convert]::ToBase64String($enc)"
            );

            String result = runPowerShell(ps).trim();
            if (result.isEmpty()) return plaintext;
            return ENCRYPTED_PREFIX + result;
        } catch (Exception e) {
            return plaintext;
        }
    }

    public static String decrypt(String value) {
        if (value == null || !value.startsWith(ENCRYPTED_PREFIX)) return value;
        String cipherBase64 = value.substring(ENCRYPTED_PREFIX.length());
        try {
            String ps = String.join("\n",
                    "Add-Type -AssemblyName System.Security",
                    "$enc   = [System.Convert]::FromBase64String('" + cipherBase64 + "')",
                    "$plain = [System.Security.Cryptography.ProtectedData]::Unprotect(",
                    "              $enc, $null,",
                    "              [System.Security.Cryptography.DataProtectionScope]::CurrentUser)",
                    "[System.Convert]::ToBase64String($plain)"
            );

            String resultBase64 = runPowerShell(ps).trim();
            if (resultBase64.isEmpty()) return value;
            return new String(java.util.Base64.getDecoder().decode(resultBase64), StandardCharsets.UTF_8);

        } catch (Exception e) {
            return value;
        }
    }

    public static boolean isEncrypted(String value) {
        return value != null && value.startsWith(ENCRYPTED_PREFIX);
    }

    private static String runPowerShell(String script) throws Exception {
        ProcessBuilder pb = new ProcessBuilder("powershell.exe", "-NonInteractive", "-NoProfile", "-Command", script);
        pb.redirectErrorStream(true);
        Process proc = pb.start();
        String output;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(proc.getInputStream(), StandardCharsets.UTF_8))) {
            output = reader.lines().collect(Collectors.joining("\n"));
        }
        proc.waitFor();
        return output;
    }
}