package dev.ccnc.home;
public final class RichWidgetLayoutTest {
    private static void check(boolean b) { if (!b) throw new AssertionError(); }
    public static void main(String[] args) {
        check(!RichWidgetLayout.fits(220, 320, 1));
        check(RichWidgetLayout.fits(410, 300, 1));
        check(!RichWidgetLayout.fits(410, 300, 2));
        RichWidgetLayout l = new RichWidgetLayout(410, 300, 1, 4, 3);
        check(l.details == 2 && l.buttons == 3);
        for (int i = 0; i < l.buttons; i++) {
            check(l.hit(l.buttonLeft(i) + l.buttonWidth / 2, l.buttonTop + l.buttonHeight / 2) == i);
            check(l.hit(l.buttonLeft(i) + l.buttonWidth / 2, l.buttonTop - 1) == -1);
        }
        check(l.hit(l.buttonLeft(0) + l.buttonWidth + l.gap / 2, l.buttonTop + 1) == -1);
        check(new RichWidgetLayout(700, 300, 1, 99, 99).details == 4);
        check(new RichWidgetLayout(700, 300, 1, 0, 0).hit(40, 250) == -1);
        System.out.println("rich widget layout: passed");
    }
}
