package org.firstinspires.ftc.teamcode.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.helper.KeybindManager;

@TeleOp(name = "Interactive Keybind Setup")
public class InteractiveKeybindMenu extends LinearOpMode {

    private enum MenuState { SELECTING_ACTION, LISTENING_FOR_INPUT, CONFIRMING }
    private MenuState currentState = MenuState.SELECTING_ACTION;
    private int selectedIndex = 0;
    private String pendingButton = "";

    private final String[] actions = {
            "Orient Toggle",
            "Intake Button",
            "Outtake (Reverse Intake)",
            "Shoot Button",
            "Force Release",
            "Waypoint Auto-Drive",
            "Reset Position"
    };

    @Override
    public void runOpMode() {
        KeybindManager.loadKeybinds();
        boolean lastDpadUp = false;
        boolean lastDpadDown = false;

        while (!isStarted() && !isStopRequested()) {
            boolean currentDpadUp = gamepad1.dpad_up;
            boolean currentDpadDown = gamepad1.dpad_down;

            switch (currentState) {
                case SELECTING_ACTION:
                    if (currentDpadUp && !lastDpadUp) {
                        selectedIndex = (selectedIndex - 1 + actions.length) % actions.length;
                    }
                    if (currentDpadDown && !lastDpadDown) {
                        selectedIndex = (selectedIndex + 1) % actions.length;
                    }

                    if (gamepad1.aWasPressed()) {
                        currentState = MenuState.LISTENING_FOR_INPUT;
                    }

                    telemetry.addData("--- KEYBIND SETUP MENU ---", "D-Pad: Navigate | A: Edit Binding");
                    for (int i = 0; i < actions.length; i++) {
                        String val = getAssignedVal(i);
                        String marker = (i == selectedIndex) ? "> " : "  ";
                        telemetry.addData(marker + actions[i], "[ %s ]", val);
                    }
                    break;

                case LISTENING_FOR_INPUT:
                    telemetry.addData("LISTENING...", "Press any button for: " + actions[selectedIndex]);
                    telemetry.addLine("Release all buttons, then press your new choice.");

                    String detected = pollGamepadInput();
                    if (detected != null) {
                        pendingButton = detected;
                        currentState = MenuState.CONFIRMING;
                    }
                    break;

                case CONFIRMING:
                    telemetry.addData("CONFIRM BINDING", "Action: " + actions[selectedIndex]);
                    telemetry.addData("New Key", "[ " + pendingButton + " ]");
                    telemetry.addLine("Press [A] to Save or [B] to Cancel");

                    if (gamepad1.aWasPressed()) {
                        applyBinding(selectedIndex, pendingButton);
                        KeybindManager.saveKeybinds();
                        currentState = MenuState.SELECTING_ACTION;
                    } else if (gamepad1.bWasPressed()) {
                        currentState = MenuState.SELECTING_ACTION;
                    }
                    break;
            }

            lastDpadUp = currentDpadUp;
            lastDpadDown = currentDpadDown;
            telemetry.update();
            sleep(20);
        }
    }

    private String getAssignedVal(int idx) {
        switch (idx) {
            case 0: return KeybindManager.orient;
            case 1: return KeybindManager.intake;
            case 2: return KeybindManager.outtake;
            case 3: return KeybindManager.shoot;
            case 4: return KeybindManager.forceRelease;
            case 5: return KeybindManager.autoDrive;
            case 6: return KeybindManager.resetPose;
            default: return "UNKNOWN";
        }
    }

    private void applyBinding(int idx, String val) {
        switch (idx) {
            case 0: KeybindManager.orient = val; break;
            case 1: KeybindManager.intake = val; break;
            case 2: KeybindManager.outtake = val; break;
            case 3: KeybindManager.shoot = val; break;
            case 4: KeybindManager.forceRelease = val; break;
            case 5: KeybindManager.autoDrive = val; break;
            case 6: KeybindManager.resetPose = val; break;
        }
    }

    private String pollGamepadInput() {
        if (gamepad1.aWasPressed()) return "A";
        if (gamepad1.bWasPressed()) return "B";
        if (gamepad1.xWasPressed()) return "X";
        if (gamepad1.yWasPressed()) return "Y";
        if (gamepad1.leftBumperWasPressed()) return "LEFT_BUMPER";
        if (gamepad1.rightBumperWasPressed()) return "RIGHT_BUMPER";
        if (gamepad1.leftTriggerWasPressed()) return "LEFT_TRIGGER";
        if (gamepad1.rightTriggerWasPressed()) return "RIGHT_TRIGGER";
        if (gamepad1.dpadLeftWasPressed()) return "DPAD_LEFT";
        if (gamepad1.dpadRightWasPressed()) return "DPAD_RIGHT";
        if (gamepad1.dpadUpWasPressed()) return "DPAD_UP";
        if (gamepad1.dpadDownWasPressed()) return "DPAD_DOWN";
        return null;
    }
}