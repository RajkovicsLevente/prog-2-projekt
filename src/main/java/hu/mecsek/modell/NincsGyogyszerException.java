package hu.mecsek.modell;

public final class NincsGyogyszerException extends IllegalStateException {
    public NincsGyogyszerException() {
        super("Elfogyott a gyógyszer. Válassz másik akciót, vagy szerezz egy adagot.");
    }
}
