#version 150

uniform sampler2D DiffuseSampler;

uniform vec4 ColorModulator;

in vec4 vertexColor;
in vec2 texCoord0;
in vec2 overlayCoord;
in vec2 lightmapCoord;

out vec4 fragColor;

void main() {
    // Alpha test: discard transparent texel
    float texAlpha = texture(DiffuseSampler, texCoord0).a;
    if (texAlpha <= 0.01) {
        discard;
    }

    // Unpack RGB from overlay (UV1) and lightmap (UV2)
    // pack2x16(lo, hi) = (lo & 0xFFFF) | ((hi & 0xFFFF) << 16)
    // Normalized as unsigned short: value / 65535.0
    ivec2 overlayPx = ivec2(overlayCoord * 65535.0);
    ivec2 lightmapPx = ivec2(lightmapCoord * 65535.0);

    int red   = overlayPx.x & 0xFFFF;
    int green = (overlayPx.x >> 16) & 0xFFFF;
    int blue  = lightmapPx.x & 0xFFFF;
    int radius = (lightmapPx.x >> 16) & 0xFFFF;

    // Output mask: RGB = outline color, A = radius encoded as radius/8.0
    // Composite decodes: clamp(floor(alpha * 8.0 + 0.5), 1, 8)
    fragColor = vec4(
        float(red) / 255.0,
        float(green) / 255.0,
        float(blue) / 255.0,
        clamp(float(radius) / 8.0, 0.0, 1.0)
    );
}
