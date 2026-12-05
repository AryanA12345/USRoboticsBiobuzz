package org.firstinspires.ftc.teamcode.helper;

import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ReadWriteFile;
import org.firstinspires.ftc.robotcore.internal.system.AppUtil;
import java.io.File;

public class KeybindManager {
    private static File keybindFile = AppUtil.getInstance().getSettingsFile("keybinds.txt");

    // Default button assignments
    public static String orient = "Y";
    public static String intake = "RIGHT_TRIGGER";
    public static String outtake = "LEFT_TRIGGER";
    public static String shoot = "RIGHT_BUMPER";
    public static String forceRelease = "LEFT_BUMPER";
    public static String autoDrive = "DPAD_UP";
    public static String resetPose = "A";

    public static void saveKeybinds() {
        String data = orient + "\n" + intake + "\n" + outtake + "\n" + shoot + "\n" + forceRelease + "\n" + autoDrive + "\n" + resetPose;
        ReadWriteFile.writeFile(keybindFile, data);
    }

    public static void loadKeybinds() {
        if (keybindFile.exists()) {
            String data = ReadWriteFile.readFile(keybindFile);
            String[] lines = data.split("\n");
            if (lines.length >= 7) {
                orient = lines[0].trim();
                intake = lines[1].trim();
                outtake = lines[2].trim();
                shoot = lines[3].trim();
                forceRelease = lines[4].trim();
                autoDrive = lines[5].trim();
                resetPose = lines[6].trim();
            }
        } else {
            saveKeybinds();
        }
    }

    // --- UNIVERSAL EVALUATORS ---

    // For actions that trigger once when pressed (Toggles / Edge-triggered)
    public static boolean checkPressed(Gamepad gp, String buttonName) {
        switch (buttonName) {
            case "A":              return gp.aWasPressed();
            case "B":              return gp.bWasPressed();
            case "X":              return gp.xWasPressed();
            case "Y":              return gp.yWasPressed();
            case "LEFT_BUMPER":    return gp.leftBumperWasPressed();
            case "RIGHT_BUMPER":   return gp.rightBumperWasPressed();
            case "LEFT_TRIGGER":   return gp.leftTriggerWasPressed();
            case "RIGHT_TRIGGER":  return gp.rightTriggerWasPressed();
            case "DPAD_UP":        return gp.dpadUpWasPressed();
            case "DPAD_DOWN":      return gp.dpadDownWasPressed();
            case "DPAD_LEFT":      return gp.dpadLeftWasPressed();
            case "DPAD_RIGHT":     return gp.dpadRightWasPressed();
            default:               return false;
        }
    }

    // For actions that require holding down continuously
    public static boolean checkHeld(Gamepad gp, String buttonName) {
        switch (buttonName) {
            case "A":              return gp.a;
            case "B":              return gp.b;
            case "X":              return gp.x;
            case "Y":              return gp.y;
            case "LEFT_BUMPER":    return gp.left_bumper;
            case "RIGHT_BUMPER":   return gp.right_bumper;
            case "LEFT_TRIGGER":   return gp.left_trigger > 0.3;
            case "RIGHT_TRIGGER":  return gp.right_trigger > 0.3;
            case "DPAD_UP":        return gp.dpad_up;
            case "DPAD_DOWN":      return gp.dpad_down;
            case "DPAD_LEFT":      return gp.dpad_left;
            case "DPAD_RIGHT":     return gp.dpad_right;
            default:               return false;
        }
    }
}