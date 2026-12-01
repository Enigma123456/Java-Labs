package lab9.bank;

public class Bank {

    public boolean transfer(Account from, Account to, int amount) {
        if (from == to || amount <= 0) {
            return false; // переказ самому собі або некоректна сума
        }

        // Визначаємо порядок блокування: спочатку рахунок із меншим id
        Account first = from.getId() < to.getId() ? from : to;
        Account second = (first == from) ? to : from;

        synchronized (first) {
            synchronized (second) {
                // Перевірка балансу ВСЕРЕДИНІ блокування, інакше баланс може змінитися
                if (from.getBalance() < amount) {
                    return false;
                }
                from.withdraw(amount);
                to.deposit(amount);
                return true;
            }
        }
    }

    public long getTotalMoney(Account[] accounts) {
        long total = 0;
        for (Account account : accounts) {
            total += account.getBalance();
        }
        return total;
    }
}
