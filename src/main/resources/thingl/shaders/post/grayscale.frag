#version 330 core

uniform sampler2D u_Input;
uniform uint u_ConversionMode;

in vec2 v_VpTexCoord;
out vec4 o_Color;

void main() {
    vec4 inputPixel = texture(u_Input, v_VpTexCoord);
    if (inputPixel.a != 0.0) {
        float gray;
        switch (u_ConversionMode) {
            case CONVERSION_MODE_AVERAGE:
                gray = (inputPixel.r + inputPixel.g + inputPixel.b) / 3.0;
                break;
            case CONVERSION_MODE_MAXIMUM:
                gray = max(inputPixel.r, max(inputPixel.g, inputPixel.b));
                break;
            case CONVERSION_MODE_REC601:
                gray = dot(inputPixel.rgb, vec3(0.299, 0.587, 0.114));
                break;
            case CONVERSION_MODE_REC709:
                gray = dot(inputPixel.rgb, vec3(0.2126, 0.7152, 0.0722));
                break;
            case CONVERSION_MODE_ONLY_RED:
                gray = inputPixel.r;
                break;
            case CONVERSION_MODE_ONLY_GREEN:
                gray = inputPixel.g;
                break;
            case CONVERSION_MODE_ONLY_BLUE:
                gray = inputPixel.b;
                break;
            default:
                o_Color = inputPixel;
                return;
        }
        o_Color = vec4(vec3(gray), inputPixel.a);
    } else {
        discard;
    }
}
