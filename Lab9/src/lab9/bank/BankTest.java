package lab9.bank;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class BankTest {
    private static final int ACCOUNTS_COUNT = 200;
    private static final int THREADS_COUNT = 5000;
    private static final int TRANSFERS_PER_THREAD = 10;
    private static final int MAX_START_BALANCE = 10_000;
    private static final int MAX_TRANSFER = 1_000;

    public static void main(String[] args) throws InterruptedException {
        Bank bank = new Bank();

        // 1. Створюємо рахунки з випадковими сумами
        Account[] accounts = new Account[ACCOUNTS_COUNT];
        for (int i = 0; i < ACCOUNTS_COUNT; i++) {
            int balance = ThreadLocalRandom.current().nextInt(MAX_START_BALANCE + 1);
            accounts[i] = new Account(i, balance);
        }

        // 2. Рахуємо загальну суму ДО
        long totalBefore = bank.getTotalMoney(accounts);
        System.out.println("Сума в банку до переказів:    " + totalBefore);

        // 3. Запускаємо тисячі потоків з випадковими переказами
        AtomicInteger success = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();
        List<Thread> threads = new ArrayList<>();

        for (int t = 0; t < THREADS_COUNT; t++) {
            Thread thread = new Thread(() -> {
                ThreadLocalRandom random = ThreadLocalRandom.current();
                for (int i = 0; i < TRANSFERS_PER_THREAD; i++) {
                    Account from = accounts[random.nextInt(ACCOUNTS_COUNT)];
                    Account to = accounts[random.nextInt(ACCOUNTS_COUNT)];
                    int amount = random.nextInt(1, MAX_TRANSFER + 1);

                    if (bank.transfer(from, to, amount)) {
                        success.incrementAndGet();
                    } else {
                        rejected.incrementAndGet();
                    }
                }
            });
            threads.add(thread);
            thread.start();
        }

        // Чекаємо завершення всіх потоків
        for (Thread thread : threads) {
            thread.join();
        }

        // 4. Рахуємо загальну суму ПІСЛЯ
        long totalAfter = bank.getTotalMoney(accounts);
        System.out.println("Сума в банку після переказів: " + totalAfter);
        System.out.println("Успішних переказів: " + success.get() + ", відхилених: " + rejected.get());

        if (totalBefore == totalAfter) {
            System.out.println("OK: суми збігаються");
        } else {
            System.out.println("ПОМИЛКА: суми не збігаються!");
        }

        // Додаткова перевірка: жоден рахунок не пішов у мінус
        for (Account account : accounts) {
            if (account.getBalance() < 0) {
                System.out.println("ПОМИЛКА: від'ємний баланс на рахунку " + account.getId());
            }
        }
    }
}
