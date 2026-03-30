package Pvp.twodhitbox.client;

import Pvp.twodhitbox.client.TwoDHitboxClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class GUI extends Screen {

    public GUI() {
        super(Text.literal("Konfiguracja 2D Hitbox"));
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        // --- GÓRNE PRZYCISKI (Ustawienia) ---
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Tylko z F3+B: " + (TwoDHitboxClient.onlyWithF3B ? "WŁĄCZONE" : "WYŁĄCZONE")),
                button -> {
                    TwoDHitboxClient.onlyWithF3B = !TwoDHitboxClient.onlyWithF3B;
                    button.setMessage(Text.literal("Tylko z F3+B: " + (TwoDHitboxClient.onlyWithF3B ? "WŁĄCZONE" : "WYŁĄCZONE")));
                }
        ).dimensions(centerX - 105, centerY - 80, 210, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Styl: " + (TwoDHitboxClient.fullBox ? "Pełne Boxy" : "Narożniki (L)")),
                button -> {
                    TwoDHitboxClient.fullBox = !TwoDHitboxClient.fullBox;
                    button.setMessage(Text.literal("Styl: " + (TwoDHitboxClient.fullBox ? "Pełne Boxy" : "Narożniki (L)")));
                }
        ).dimensions(centerX - 105, centerY - 55, 210, 20).build());

        // --- SUWAKI RGB (Po lewej stronie) ---
        this.addDrawableChild(new RGBSlider(centerX - 105, centerY - 20, 100, 20, "Czerwony (R)", TwoDHitboxClient.red, val -> TwoDHitboxClient.red = val));
        this.addDrawableChild(new RGBSlider(centerX - 105, centerY + 5, 100, 20, "Zielony (G)", TwoDHitboxClient.green, val -> TwoDHitboxClient.green = val));
        this.addDrawableChild(new RGBSlider(centerX - 105, centerY + 30, 100, 20, "Niebieski (B)", TwoDHitboxClient.blue, val -> TwoDHitboxClient.blue = val));

        // --- PRZYCISK ZAMKNIJ (Na dole) ---
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Zapisz i zamknij"),
                button -> this.close()
        ).dimensions(centerX - 105, centerY + 70, 210, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Rysuje przyciemnione tło i przyciski
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);

        // --- PODGLĄD KOLORU (Po prawej stronie) ---
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        int previewX = centerX + 15; // Przesunięte na prawo od suwaków
        int previewY = centerY - 20;
        int previewWidth = 90;
        int previewHeight = 70;

        // Łączymy R, G, B w jeden kod szesnastkowy koloru (ARGB) potrzebny do narysowania kwadratu
        int color = 0xFF000000 | (TwoDHitboxClient.red << 16) | (TwoDHitboxClient.green << 8) | TwoDHitboxClient.blue;

        // Rysujemy białą obramówkę (nieco większy kwadrat)
        context.fill(previewX - 2, previewY - 2, previewX + previewWidth + 2, previewY + previewHeight + 2, 0xFFFFFFFF);

        // Rysujemy główny kolor z naszych zmiennych w środku obramówki
        context.fill(previewX, previewY, previewX + previewWidth, previewY + previewHeight, color);

        // Dodajemy fajny podpis nad podglądem
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Podgląd koloru"), previewX + (previewWidth / 2), previewY - 12, 0xAAAAAA);
    }

    @Override
    public void close() {
        // Zapisuje nowe kolory i ustawienia prosto do pliku .json
        ConfigManager.save();

        // Zamyka ekran (wraca do gry)
        super.close();
    }
}