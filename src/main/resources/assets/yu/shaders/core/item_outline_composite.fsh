#version 150

uniform sampler2D OutlineSampler;
uniform sampler2D OutlineDepthSampler;
uniform sampler2D MainDepthSampler;

uniform float AlphaThreshold;
uniform float MaxSearchRadius;
uniform float DepthEpsilon;
uniform float EnableDepthOcclusion;
uniform float UseFirstPersonHandFastPath;
uniform vec2 ScreenSize;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec4 maskCenter = texture(OutlineSampler, texCoord);

    // If this pixel is inside the item mask, no outline here
    if (maskCenter.a > AlphaThreshold) {
        discard;
    }

    vec2 texelSize = 1.0 / ScreenSize;
    float searchRadius = MaxSearchRadius;

    // Search in 8 directions for mask edge pixels
    bool foundEdge = false;
    vec3 outlineColor = vec3(0.0);

    for (int i = 0; i < 8; i++) {
        float angle = float(i) * 0.785398; // PI/4
        vec2 dir = vec2(cos(angle), sin(angle));

        // Try at full radius first
        vec2 offset = dir * searchRadius * texelSize;
        vec4 sample0 = texture(OutlineSampler, texCoord + offset);

        if (sample0.a > AlphaThreshold) {
            foundEdge = true;
            outlineColor = sample0.rgb;
            break;
        }

        // Also try at half radius for closer edges
        if (searchRadius > 2.0) {
            vec2 halfOffset = dir * (searchRadius * 0.5) * texelSize;
            vec4 sample1 = texture(OutlineSampler, texCoord + halfOffset);
            if (sample1.a > AlphaThreshold) {
                foundEdge = true;
                outlineColor = sample1.rgb;
                break;
            }
        }
    }

    // Final fallback: check immediate neighbors (1 pixel)
    if (!foundEdge) {
        for (int i = 0; i < 4; i++) {
            vec2 offset;
            if (i == 0) offset = vec2(1.0, 0.0) * texelSize;
            else if (i == 1) offset = vec2(-1.0, 0.0) * texelSize;
            else if (i == 2) offset = vec2(0.0, 1.0) * texelSize;
            else offset = vec2(0.0, -1.0) * texelSize;

            vec4 sample0 = texture(OutlineSampler, texCoord + offset);
            if (sample0.a > AlphaThreshold) {
                foundEdge = true;
                outlineColor = sample0.rgb;
                break;
            }
        }
    }

    if (!foundEdge) {
        discard;
    }

    // Depth occlusion check
    if (EnableDepthOcclusion > 0.5 && UseFirstPersonHandFastPath < 0.5) {
        float mainDepth = texture(MainDepthSampler, texCoord).r;
        float outlineDepth = texture(OutlineDepthSampler, texCoord).r;
        if (abs(mainDepth - outlineDepth) > DepthEpsilon) {
            discard;
        }
    }

    fragColor = vec4(outlineColor, 1.0);
}
