// BankAccountTest.java
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

class BankAccountTest {

    private BankAccount account;

    @BeforeEach
    void setUp() {
        account = new BankAccount("12345", 1000.0);
    }

    // 1. Тестирование возвращаемого значения метода

    @Test
    @DisplayName("Проверка корректного возвращения баланса после операций")
    void testGetBalanceAfterOperations() {
        account.deposit(500.0);
        assertEquals(1500.0, account.getBalance(), 0.001);

        account.withdraw(200.0);
        assertEquals(1300.0, account.getBalance(), 0.001);
    }

    @Test
    @DisplayName("Проверка возвращения номера счета")
    void testGetAccountNumber() {
        assertEquals("12345", account.getAccountNumber());
    }

    @Test
    @DisplayName("Проверка статуса активности счета")
    void testIsActive() {
        assertTrue(account.isActive());
        account.deactivate();
        assertFalse(account.isActive());
    }

    @Test
    @DisplayName("Проверка расчета процентов для активного счета")
    void testCalculateMonthlyInterestForActiveAccount() {
        double interest = account.calculateMonthlyInterest(12.0);
        assertEquals(10.0, interest, 0.001);
    }

    @Test
    @DisplayName("Проверка возвращения 0 для неактивного счета")
    void testCalculateMonthlyInterestForInactiveAccount() {
        account.deactivate();
        double interest = account.calculateMonthlyInterest(12.0);
        assertEquals(0.0, interest, 0.001);
    }

    @Test
    @DisplayName("Проверка расчета с разными процентными ставками")
    void testCalculateMonthlyInterestWithDifferentRates() {
        assertEquals(5.0, account.calculateMonthlyInterest(6.0), 0.001);
        assertEquals(10.0, account.calculateMonthlyInterest(12.0), 0.001);
        assertEquals(20.0, account.calculateMonthlyInterest(24.0), 0.001);
    }

    // 2. Тестирование генерации исключений

    @Test
    @DisplayName("Конструктор: IllegalArgumentException при null номере счета")
    void testConstructorWithNullAccountNumber() {
        assertThrows(IllegalArgumentException.class, () -> {
            new BankAccount(null, 100.0);
        });
    }

    @Test
    @DisplayName("Конструктор: исключение при отрицательном начальном балансе")
    void testConstructorWithNegativeBalance() {
        assertThrows(IllegalArgumentException.class, () -> {
            new BankAccount("123", -100.0);
        });
    }

    @Test
    @DisplayName("deposit: IllegalStateException при пополнении неактивного счета")
    void testDepositOnInactiveAccount() {
        account.deactivate();
        assertThrows(IllegalStateException.class, () -> {
            account.deposit(100.0);
        });
    }

    @Test
    @DisplayName("deposit: IllegalArgumentException при отрицательной сумме пополнения")
    void testDepositWithNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> {
            account.deposit(-50.0);
        });
    }

    @Test
    @DisplayName("withdraw: InsufficientFundsException при недостатке средств")
    void testWithdrawWithInsufficientFunds() {
        assertThrows(InsufficientFundsException.class, () -> {
            account.withdraw(1500.0);
        });
    }

    @Test
    @DisplayName("withdraw: исключения при невалидных параметрах")
    void testWithdrawWithInvalidParameters() {
        assertThrows(IllegalArgumentException.class, () -> {
            account.withdraw(-50.0);
        });
        
        account.deactivate();
        assertThrows(IllegalStateException.class, () -> {
            account.withdraw(100.0);
        });
    }

    @Test
    @DisplayName("transfer: исключения при null целевом счете")
    void testTransferWithNullTarget() {
        assertThrows(IllegalArgumentException.class, () -> {
            account.transfer(null, 100.0);
        });
    }

    @Test
    @DisplayName("transfer: исключения при переводе на неактивный счет")
    void testTransferToInactiveAccount() {
        BankAccount target = new BankAccount("67890", 500.0);
        target.deactivate();
        assertThrows(IllegalStateException.class, () -> {
            account.transfer(target, 100.0);
        });
    }

    @Test
    @DisplayName("transfer: исключения при переводе с неактивного счета")
    void testTransferFromInactiveAccount() {
        BankAccount target = new BankAccount("67890", 500.0);
        account.deactivate();
        assertThrows(IllegalStateException.class, () -> {
            account.transfer(target, 100.0);
        });
    }

    @Test
    @DisplayName("calculateMonthlyInterest: IllegalArgumentException при отрицательной ставке")
    void testCalculateMonthlyInterestWithNegativeRate() {
        assertThrows(IllegalArgumentException.class, () -> {
            account.calculateMonthlyInterest(-5.0);
        });
    }

    // 3. Тестирование на отсутствие исключений

    @Test
    @DisplayName("transfer не бросает исключения при корректных данных")
    void testTransferWithoutExceptions() {
        BankAccount target = new BankAccount("67890", 500.0);
        assertDoesNotThrow(() -> {
            account.transfer(target, 100.0);
        });
    }

    @Test
    @DisplayName("расчет процентов не бросает исключения при положительной ставке")
    void testCalculateMonthlyInterestWithoutExceptions() {
        assertDoesNotThrow(() -> {
            account.calculateMonthlyInterest(5.0);
        });
    }

    // 4. Тестирование чтения из символьного потока

    @Test
    @DisplayName("readFromReader: корректное создание объекта из валидных данных")
    void testReadFromReaderWithValidData() throws IOException {
        String data = "54321,2000.0,true";
        Reader reader = new StringReader(data);
        BankAccount acc = BankAccount.readFromReader(reader);
        
        assertEquals("54321", acc.getAccountNumber());
        assertEquals(2000.0, acc.getBalance(), 0.001);
        assertTrue(acc.isActive());
    }

    @Test
    @DisplayName("readFromReader: обработка неактивного счета при чтении")
    void testReadFromReaderWithInactiveAccount() throws IOException {
        String data = "54321,2000.0,false";
        Reader reader = new StringReader(data);
        BankAccount acc = BankAccount.readFromReader(reader);
        
        assertEquals("54321", acc.getAccountNumber());
        assertEquals(2000.0, acc.getBalance(), 0.001);
        assertFalse(acc.isActive());
    }

    @Test
    @DisplayName("readFromReader: IOException при неверном формате данных")
    void testReadFromReaderWithInvalidFormat() {
        String data = "54321,2000.0";
        Reader reader = new StringReader(data);
        
        assertThrows(IOException.class, () -> {
            BankAccount.readFromReader(reader);
        });
    }

    @Test
    @DisplayName("readFromReader: исключение при пустых данных")
    void testReadFromReaderWithEmptyData() {
        String data = "";
        Reader reader = new StringReader(data);
        
        assertThrows(IOException.class, () -> {
            BankAccount.readFromReader(reader);
        });
    }

    @Test
    @DisplayName("readFromReader: IOException при нечисловом балансе")
    void testReadFromReaderWithNonNumericBalance() {
        String data = "54321,not_a_number,true";
        Reader reader = new StringReader(data);
        
        assertThrows(IOException.class, () -> {
            BankAccount.readFromReader(reader);
        });
    }
}