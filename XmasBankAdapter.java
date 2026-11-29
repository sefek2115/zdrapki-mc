package pl.xmasbank.scratch.bank;

import net.minecraft.server.level.ServerPlayer;
import pl.xmasbank.Bank;

/** Adapter do pl.xmasbank.Bank (Bank.apply zapisuje historie i wysyla animacje salda). */
public final class XmasBankAdapter implements BankGateway {
    @Override
    public long balance(ServerPlayer p) {
        return Bank.balance(p);
    }

    @Override
    public boolean withdraw(ServerPlayer p, long amount, String title) {
        if (amount <= 0 || Bank.balance(p) < amount) return false;
        Bank.apply(p, -amount, "sys", "", title, "");
        return true;
    }

    @Override
    public void deposit(ServerPlayer p, long amount, String title, String note) {
        if (amount > 0) Bank.apply(p, amount, "sys", "", title, note == null ? "" : note);
    }
}
