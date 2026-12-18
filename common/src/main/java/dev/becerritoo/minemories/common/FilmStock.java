package dev.becerritoo.minemories.common;

/** 即影即有沿用服务器容量与可调 ISO；负片的感光度由乳剂决定。 */
public enum FilmStock {
    INSTANT("film_roll", "即时相纸", 0, 0),
    DAYLIGHT("film_daylight", "日光彩负", 0, 36),
    PORTRAIT("film_portrait", "人像彩负", 2, 24),
    MONO("film_mono", "夜景黑白", 3, 18);

    public final String id, title;
    public final int iso, frames;

    FilmStock(String id, String title, int iso, int frames) {
        this.id = id;
        this.title = title;
        this.iso = iso;
        this.frames = frames;
    }

    public String label() {
        return this == INSTANT ? title : title + " · ISO " + (100 << iso);
    }

    public Optics dial(int mm, Optics.Mode mode, int aperture, int shutter, int sensitivity) {
        if (this == INSTANT) return Optics.dial(mm, mode, aperture, shutter, sensitivity);
        return mode == Optics.Mode.AUTO ? new Optics(mm, mode, 2, 2 + iso, iso)
                : Optics.dial(mm, mode, aperture, shutter, iso);
    }
}
