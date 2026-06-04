package com.smartcollege.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Call;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;

@Service
public class TwilioService {

    @Value("${twilio.account-sid:}")
    private String accountSid;

    @Value("${twilio.auth-token:}")
    private String authToken;

    @Value("${twilio.phone-number:}")
    private String fromNumber;

    public void sendSms(String toNumber, String body) {
        if (accountSid == null || accountSid.isBlank() || authToken == null || authToken.isBlank()) {
            System.out.println("[MOCK SMS] Twilio properties are not configured. SMS Logged:");
            System.out.println("  From: " + fromNumber);
            System.out.println("  To  : " + toNumber);
            System.out.println("  Body: " + body);
            return;
        }
        try {
            Twilio.init(accountSid, authToken);
            Message.creator(
                    new PhoneNumber(toNumber),
                    new PhoneNumber(fromNumber),
                    body
            ).create();
            System.out.println("[SMS SENT SUCCESSFUL] Sent to: " + toNumber);
        } catch (Exception e) {
            System.err.println("[TWILIO ERROR] Failed to send SMS: " + e.getMessage());
        }
    }

    public void makeCall(String toNumber, String twimlUrl) {
        if (accountSid == null || accountSid.isBlank() || authToken == null || authToken.isBlank()) {
            System.out.println("[MOCK CALL] Twilio properties are not configured. Voice call logged:");
            System.out.println("  From  : " + fromNumber);
            System.out.println("  To    : " + toNumber);
            System.out.println("  TwiML : " + twimlUrl);
            return;
        }
        try {
            Twilio.init(accountSid, authToken);
            Call.creator(
                    new PhoneNumber(toNumber),
                    new PhoneNumber(fromNumber),
                    new URI(twimlUrl)
            ).create();
            System.out.println("[CALL PLACED SUCCESSFUL] Dialing: " + toNumber);
        } catch (Exception e) {
            System.err.println("[TWILIO ERROR] Failed to initiate voice call: " + e.getMessage());
        }
    }
}
