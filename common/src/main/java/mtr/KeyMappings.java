package mtr;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
#if MC_VERSION < "260200"
import org.lwjgl.glfw.GLFW;
#endif

public interface KeyMappings {

	KeyMapping.Category MTR_CATEGORY = KeyMapping.Category.register(MTR.id("keybinding"));

#if MC_VERSION >= "260200"
	// MC 26.3 uses SDL scancodes for keyboard input (InputConstants.Type.KEYBOARD) and exposes no
	// keypad constants; the SDL scancodes are used directly for the keypad debug keys.
	InputConstants.Type KEY_TYPE = InputConstants.Type.KEYBOARD;
	int KEY_Z = InputConstants.KEY_Z;
	int KEY_UP = InputConstants.KEY_UP;
	int KEY_DOWN = InputConstants.KEY_DOWN;
	int KEY_LEFT = InputConstants.KEY_LEFT;
	int KEY_RIGHT = InputConstants.KEY_RIGHT;
	int KEY_KP_4 = 92;  // SDL_SCANCODE_KP_4
	int KEY_KP_5 = 93;  // SDL_SCANCODE_KP_5
	int KEY_KP_6 = 94;  // SDL_SCANCODE_KP_6
	int KEY_KP_7 = 95;  // SDL_SCANCODE_KP_7
	int KEY_KP_8 = 96;  // SDL_SCANCODE_KP_8
	int KEY_KP_9 = 97;  // SDL_SCANCODE_KP_9
	int KEY_KP_SUBTRACT = 86;  // SDL_SCANCODE_KP_MINUS
	int KEY_KP_ADD = 87;  // SDL_SCANCODE_KP_PLUS
#else
	InputConstants.Type KEY_TYPE = InputConstants.Type.KEYSYM;
	int KEY_Z = GLFW.GLFW_KEY_Z;
	int KEY_UP = GLFW.GLFW_KEY_UP;
	int KEY_DOWN = GLFW.GLFW_KEY_DOWN;
	int KEY_LEFT = GLFW.GLFW_KEY_LEFT;
	int KEY_RIGHT = GLFW.GLFW_KEY_RIGHT;
	int KEY_KP_4 = GLFW.GLFW_KEY_KP_4;
	int KEY_KP_5 = GLFW.GLFW_KEY_KP_5;
	int KEY_KP_6 = GLFW.GLFW_KEY_KP_6;
	int KEY_KP_7 = GLFW.GLFW_KEY_KP_7;
	int KEY_KP_8 = GLFW.GLFW_KEY_KP_8;
	int KEY_KP_9 = GLFW.GLFW_KEY_KP_9;
	int KEY_KP_SUBTRACT = GLFW.GLFW_KEY_KP_SUBTRACT;
	int KEY_KP_ADD = GLFW.GLFW_KEY_KP_ADD;
#endif

	KeyMapping LIFT_MENU = new KeyMapping("key.mtr.lift_menu", KEY_TYPE, KEY_Z, MTR_CATEGORY);
	KeyMapping TRAIN_ACCELERATE = new KeyMapping("key.mtr.train_accelerate", KEY_TYPE, KEY_UP, MTR_CATEGORY);
	KeyMapping TRAIN_BRAKE = new KeyMapping("key.mtr.train_brake", KEY_TYPE, KEY_DOWN, MTR_CATEGORY);
	KeyMapping TRAIN_NEUTRAL = new KeyMapping("key.mtr.train_neutral", KEY_TYPE, KEY_RIGHT, MTR_CATEGORY);
	KeyMapping TRAIN_TOGGLE_DOORS = new KeyMapping("key.mtr.train_toggle_doors", KEY_TYPE, KEY_LEFT, MTR_CATEGORY);
	KeyMapping DEBUG_1_NEGATIVE = new KeyMapping("key.mtr.debug_1_negative", KEY_TYPE, KEY_KP_4, MTR_CATEGORY);
	KeyMapping DEBUG_2_NEGATIVE = new KeyMapping("key.mtr.debug_2_negative", KEY_TYPE, KEY_KP_5, MTR_CATEGORY);
	KeyMapping DEBUG_3_NEGATIVE = new KeyMapping("key.mtr.debug_3_negative", KEY_TYPE, KEY_KP_6, MTR_CATEGORY);
	KeyMapping DEBUG_1_POSITIVE = new KeyMapping("key.mtr.debug_1_positive", KEY_TYPE, KEY_KP_7, MTR_CATEGORY);
	KeyMapping DEBUG_2_POSITIVE = new KeyMapping("key.mtr.debug_2_positive", KEY_TYPE, KEY_KP_8, MTR_CATEGORY);
	KeyMapping DEBUG_3_POSITIVE = new KeyMapping("key.mtr.debug_3_positive", KEY_TYPE, KEY_KP_9, MTR_CATEGORY);
	KeyMapping DEBUG_ROTATE_CATEGORY_NEGATIVE = new KeyMapping("key.mtr.debug_cycle_negative", KEY_TYPE, KEY_KP_SUBTRACT, MTR_CATEGORY);
	KeyMapping DEBUG_ROTATE_CATEGORY_POSITIVE = new KeyMapping("key.mtr.debug_cycle_positive", KEY_TYPE, KEY_KP_ADD, MTR_CATEGORY);
}
