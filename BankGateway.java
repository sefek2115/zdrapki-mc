package pl.xmasbank.scratch.bank;

import net.minecraft.server.level.ServerPlayer;

/** Jedyny punkt styku zdrapek z ekonomia xmasbank. */
public interface BankGateway {
    long balance(ServerPlayer player);

    /** Pobiera kwote z konta; false jesli brak srodkow (nic nie zmienia). */
    boolean withdraw(ServerPlayer player, long amount, String title);

    /** Wplaca wygrana na konto. note != "" pokazuje duza animacje na srodku ekranu. */
    void deposit(ServerPlayer player, long amount, String title, String note);
}
