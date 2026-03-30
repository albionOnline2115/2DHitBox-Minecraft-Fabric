package Pvp.twodhitbox.client;

import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import java.util.function.Consumer;

public class RGBSlider extends SliderWidget {
    private final String prefix;
    private final Consumer<Integer> onChange;

    public RGBSlider(int x, int y, int width, int height, String prefix, int initialValue, Consumer<Integer> onChange) {
        // Suwaki w MC działają w skali 0.0 - 1.0, więc dzielimy przez 255
        super(x, y, width, height, Text.empty(), initialValue / 255.0);
        this.prefix = prefix;
        this.onChange = onChange;
        this.updateMessage();
    }

    @Override
    protected void updateMessage() {
        // Tekst na suwaku, np. "Czerwony (R): 255"
        this.setMessage(Text.literal(prefix + ": " + (int)(this.value * 255)));
    }

    @Override
    protected void applyValue() {
        // Zapisuje wartość na bieżąco, gdy przeciągasz suwak
        onChange.accept((int)(this.value * 255));
    }
}