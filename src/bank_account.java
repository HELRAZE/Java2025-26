import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class bank_account {
    private ArrayList<account> list_of_acc = new ArrayList<account>();
    private ArrayList<Transaction> list_of_tr = new ArrayList<Transaction>();

    public void menu() {
        int choice = 0;
        loadAccounts("Accounts.json");
        loadTransactions("Transactions.json");
        Scanner scanner = new Scanner(System.in);
        do {
            try {
                choice = 0;
                System.out.println("===Банковский счет===");
                System.out.println("Выберите операцию:");
                System.out.println("1. Cоздать счет");
                System.out.println("2. Удалить счет");
                System.out.println("3. Внести деньги");
                System.out.println("4. Снять деньги");
                System.out.println("5. Новый перевод");
                System.out.println("6. Список транзакций");
                System.out.println("7. Список счетов");
                System.out.println("8. Поиск по счетам");
                System.out.println("9. Поиск по транзакциям");
                System.out.println("10. Показать баланс");
                System.out.println("11. Выход");
                System.out.println("Ваш выбор: ");
                choice = scanner.nextInt();
                if (choice < 1 || choice > 11) {
                    throw new IllegalArgumentException("Ошибка: Выберите число от 1 до 11.");
                }

            } catch (InputMismatchException e) {
                System.out.println("Ошибка: введите целое число.");
                scanner.nextLine();
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
            if (choice != 0) {
                System.out.println("Вы выбрали операцию: " + choice);
            }
            switch (choice) {
                case 1:
                    create_acc();
                    SaveAccToJson("Accounts.json");
                    break;
                case 2:
                    delete_acc();
                    SaveAccToJson("Accounts.json");
                    break;
                case 4:
                    withdraw();
                    break;
                case 3:
                    deposit();
                    break;
                case 10:
                    balance();
                    break;
                case 6:
                    WriteTrToFile("Transactions.json");
                    showTransactions();
                    break;
                case 8:
                    search_by_acc();
                    break;
                case 5:
                    translation();
                    break;
                case 9:
                    search_by_transactions();
                    break;
                case 7:
                    showAccounts();
                    break;
                case 11:
                    System.out.println("Выход из программы.");
                    break;
            }
        } while (choice != 11);
    }

    public void create_acc() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("Введите название счёта: ");
            String name = scanner.nextLine().trim();

            try {
                for (account acc : list_of_acc) {
                    if (acc.getName().equals(name)) {
                        throw new Exception("Счет с именем '" + name + "' уже существует.");
                    }
                }

                list_of_acc.add(new account(name));
                System.out.println("Вы успешно создали счёт: " + name);
                break;

            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
                System.out.println("Пожалуйста, попробуйте другое имя.");
            }
        }
    }

    public void withdraw() {
        System.out.println("Введите название счета: ");
        Scanner scanner = new Scanner(System.in);
        String name = scanner.nextLine();
        account acc_to_withdraw = null;
        for (account acc : list_of_acc) {
            if (name.equals(acc.getName())) {
                acc_to_withdraw = acc;
                break;
            }
        }

        if (acc_to_withdraw == null) {
            System.out.println("Ошибка: Счет с названием " + name + " не существует.");
            return;
        }

        System.out.println("Введите сумму для снятия:");
        int sum = 0;
        try {
            sum = scanner.nextInt();
        } catch (java.util.InputMismatchException e) {
            System.out.println("Ошибка: введите целое число.");
            return;
        }

        if (sum <= 0) {
            System.out.println("Ошибка: Сумма снятия должна быть положительной.");
            return;
        }

        if (acc_to_withdraw.getBalance() < sum) {
            System.out.println("Ошибка: Недостаточно средств на счете " + name + ".");
            System.out.println("Текущий баланс: " + acc_to_withdraw.getBalance());
            return;
        }

        acc_to_withdraw.setBalance(-sum);

        list_of_tr.add(new Transaction("Withdraw", sum, acc_to_withdraw));

        System.out.println("Снятие успешно. Новый баланс счета " + name + ": " + acc_to_withdraw.getBalance());
    }


    public void deposit() {
        System.out.println("Введите название счета: ");
        Scanner scanner = new Scanner(System.in);
        String name = scanner.nextLine();
        account acc_to_dep = null;
        for (account acc : list_of_acc) {
            if (name.equals(acc.getName())) {
                acc_to_dep = acc;
                break;
            }
        }
        if (acc_to_dep == null) {
            System.out.println("Ошибка: Счет с названием " + name + " не существует");
            return;
        }
        System.out.println("Введите сумму для депозита:");
        int sum = 0;
        try {
            sum = scanner.nextInt();
        } catch (java.util.InputMismatchException e) {
            System.out.println("Ошибка: Пожалуйста, введите целое число.");
            return;
        }
        if (sum <= 0) {
            System.out.println("Ошибка: Сумма депозита должна быть положительной.");
            return;
        }
        acc_to_dep.setBalance(sum);
        list_of_tr.add(new Transaction("Deposit", sum, acc_to_dep));
        System.out.println("Депозит успешно выполнен. Новый баланс счета " + name + ": " + acc_to_dep.getBalance());
    }

    public void WriteTrToFile(String filename) {
        if (list_of_tr.isEmpty()) {
            System.out.println("Список транзакций пуст. Создан пустой Json-файл.");
        }
        JSONArray AllTrans = new JSONArray();
        for (int i = 0; i < list_of_tr.size(); ++i) {
            Transaction transaction = list_of_tr.get(i);
            JSONObject JsonTrans = new JSONObject();
            JsonTrans.put("curr_date", transaction.getCurr_date());
            JsonTrans.put("sum", transaction.getSum());
            JsonTrans.put("type_operation", transaction.getType_operation());
            if (transaction.getDestination() != null) {
                JsonTrans.put("destination", transaction.getDestination().getName());
            } else {
                JsonTrans.put("destination", null);
            }
            if (transaction.getSender() != null) {
                JsonTrans.put("sender", transaction.getSender().getName());
            } else {
                JsonTrans.put("sender", null);
            }
            AllTrans.add(JsonTrans);
        }
        try (FileWriter file = new FileWriter(filename)) {
            file.write(AllTrans.toJSONString());
            file.flush();
            System.out.println("Данные " + AllTrans.size() + " транзакций сохранены в файл: " + filename);
        } catch (IOException e) {
            System.out.println("Ошибка при записи в файл: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void SaveAccToJson(String filename) {
        if (list_of_acc.isEmpty()) {
            System.out.println("Ошибка: Список счетов пуст. Сохранение невозможно.");
            return;
        }
        JSONArray AccArray = new JSONArray();
        for (account acc : list_of_acc) {
            JSONObject AccObj = new JSONObject();
            AccObj.put("name", acc.getName());
            AccObj.put("balance", acc.getBalance());
            AccObj.put("BIK", acc.getBIK());
            AccArray.add(AccObj);
        }
        try (FileWriter file = new FileWriter(filename)) {
            file.write(AccArray.toJSONString());
            file.flush();
            System.out.println("Данные " + list_of_acc.size() + " счетов сохранены в файл: " + filename);
        } catch (IOException e) {
            System.out.println("Ошибка при записи в файл: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void search_by_acc() {
        Scanner scanner = new Scanner(System.in);
        String searchName = null;
        int searchBIK = 0;
        ArrayList<account> FoundAcc = new ArrayList<account>();
        System.out.println("--- Поиск Аккаунта ---");
        System.out.println("Введите имя аккаунта для поиска (оставьте пустым для пропуска): ");
        String Name = scanner.nextLine().trim();
        if (!Name.isEmpty()) {
            searchName = Name;
        }
        System.out.println("Введите БИК для поиска (0 для пропуска): ");
        String BIK = scanner.nextLine().trim();
        try {
            searchBIK = Integer.parseInt(BIK);
        } catch (NumberFormatException e) {
            searchBIK = 0;
        }
        for (account acc : list_of_acc) {
            boolean NameComp = true;
            boolean BIKComp = true;
            if (searchName != null && !searchName.isEmpty()) {
                if (!acc.getName().equals(searchName)) {
                    NameComp = false;
                }
            }
            if (searchBIK != 0) {
                if (acc.getBIK() != searchBIK) {
                    BIKComp = false;
                }
            }
            if (NameComp && BIKComp) {
                FoundAcc.add(acc);
            }
        }

        if (FoundAcc.isEmpty()) {
            System.out.println("Аккаунты, соответствующие критериям, не найдены.");
        } else {
            System.out.println("--- Найдено аккаунтов: " + FoundAcc.size() + " ---");
            for (account acc : FoundAcc) {
                System.out.println("Имя: " + acc.getName() + ", БИК: " + acc.getBIK() + ", Баланс: " + acc.getBalance());
            }
        }
    }

    public void showTransactions() {
        if (list_of_tr.isEmpty()) {
            System.out.println("Нет зарегистрированных транзакций.");
            return;
        }

        System.out.println("СПИСОК ВСЕХ ТРАНЗАКЦИЙ:");

        for (int i = 0; i < list_of_tr.size(); i++) {
            Transaction tr = list_of_tr.get(i);

            String SendName = "N/A";
            if (tr.getSender() != null) {
                SendName = (tr.getSender().getName() != null) ? tr.getSender().getName() : "N/A";
            }
            String DestName = "N/A";
            if (tr.getDestination() != null) {
                DestName = (tr.getDestination().getName() != null) ? tr.getDestination().getName() : "N/A";
            }
            System.out.println("[" + (i + 1) + "] Дата: " + tr.getCurr_date() + " | Тип: " + tr.getType_operation() + " | Сумма: " + tr.getSum() + " | От: " + SendName + " | Кому: " + DestName);
        }
    }


    public void translation() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Введите название счета с которого переводим: ");
        String name1 = scanner.nextLine();
        System.out.println("Введите название счета на который переводим: ");
        String name2 = scanner.nextLine();

        if (name1.equals(name2)) {
            System.out.println("Ошибка: Нельзя перевести средства со счета на тот же самый счет.");
            return;
        }

        System.out.println("Введите сумму перевода");
        int value = 0;
        try {
            value = scanner.nextInt();
        } catch (java.util.InputMismatchException e) {
            System.out.println("Ошибка: Пожалуйста, введите целое число.");
            return;
        }

        if (value <= 0) {
            System.out.println("Ошибка: Сумма перевода должна быть положительной.");
            return;
        }

        account account_1 = null;
        account account_2 = null;

        for (int i = 0; i < list_of_acc.size(); ++i) {
            if (list_of_acc.get(i).getName().equals(name1)) {
                account_1 = list_of_acc.get(i);
            }
            if (list_of_acc.get(i).getName().equals(name2)) {
                account_2 = list_of_acc.get(i);
            }
            if (account_1 != null && account_2 != null) {
                break;
            }
        }

        if (account_1 == null) {
            System.out.println("Ошибка: Счет-отправитель " + name1 + " не найден.");
            return;
        }

        if (account_2 == null) {
            System.out.println("Ошибка: Счет-получатель " + name2 + " не найден.");
            return;
        }
        account_1.setBalance(-value);
        account_2.setBalance(value);
        System.out.println("Перевод успешно выполнен.");
        System.out.println("Новый баланс счета " + name1 + ": " + account_1.getBalance());
        System.out.println("Новый баланс счета " + name2 + ": " + account_2.getBalance());

        list_of_tr.add(new Transaction("Translation", value, account_2, account_1));
    }

    public void balance() {
        System.out.println("Введите название счета: ");
        Scanner scanner = new Scanner(System.in);
        String name = scanner.nextLine();

        for (int i = 0; i < list_of_acc.size(); ++i) {
            if (name.equals(list_of_acc.get(i).getName())) {
                System.out.println(list_of_acc.get(i).getBalance());
            }
        }

    }

    public void search_by_transactions() {
        Scanner scanner = new Scanner(System.in);
        if (list_of_tr.isEmpty()) {
            System.out.println("Нет зарегистрированных транзакций для поиска.");
            return;
        }

        System.out.println("ПОИСК ТРАНЗАКЦИЙ (Оставьте поле пустым, чтобы пропустить):");
        System.out.println("Введите тип операции (Deposit, Withdraw, Translation): ");
        String searchType = scanner.nextLine().trim();
        System.out.println("Введите имя счета (Отправитель или Получатель): ");
        String SearchName = scanner.nextLine().trim();
        System.out.println("Введите минимальную сумму (0 для пропуска): ");
        String MinSum = scanner.nextLine().trim();
        int minSum = 0;
        try {
            if (!MinSum.isEmpty()) {
                minSum = Integer.parseInt(MinSum);
            }
        } catch (NumberFormatException e) {
            System.out.println("Некорректный ввод минимальной суммы. Поиск будет выполнен без этого критерия.");
        }

        ArrayList<Transaction> FoundTrans = new ArrayList<Transaction>();

        boolean IsSearch = !searchType.isEmpty() || !SearchName.isEmpty() || minSum > 0;

        for (Transaction tr : list_of_tr) {
            boolean TypeComp = searchType.isEmpty() || tr.getType_operation().equals(searchType);
            boolean AccComp = SearchName.isEmpty();
            if (!AccComp) {
                String nameToMatch = SearchName;
                if (tr.getSender() != null && tr.getSender().getName().contains(nameToMatch)) {
                    AccComp = true;
                }
                if (!AccComp && tr.getDestination() != null && tr.getDestination().getName().contains(nameToMatch)) {
                    AccComp = true;
                }
            }

            boolean SumComp = minSum <= 0 || tr.getSum() >= minSum;

            if (TypeComp && AccComp && SumComp) {
                FoundTrans.add(tr);
            }
        }

        if (IsSearch) {
            System.out.println(String.format("РЕЗУЛЬТАТЫ: Найдено %d транзакций.", FoundTrans.size()));
        } else {
            System.out.println(String.format("ВЫВОД ТРАНЗАКЦИЙ: Всего %d транзакций.", FoundTrans.size()));
        }

        if (FoundTrans.isEmpty()) {
            System.out.println("Нет транзакций, соответствующих заданным критериям.");
        } else {
            for (Transaction tr : FoundTrans) {
                String SendName = (tr.getSender() != null && tr.getSender().getName() != null) ? tr.getSender().getName() : "N/A";
                String DestName = (tr.getDestination() != null && tr.getDestination().getName() != null) ? tr.getDestination().getName() : "N/A";
                String output = String.format("[%s] Тип: %s, Сумма: %d, От: %s, Кому: %s", tr.getCurr_date(), tr.getType_operation(), tr.getSum(), SendName, DestName);
                System.out.println(output);
            }
        }
    }

    public void showAccounts() {
        if (list_of_acc.isEmpty()) {
            System.out.println("В системе не зарегистрировано ни одного счета.");
            return;
        }
        System.out.println("СПИСОК СЧЕТОВ:");
        for (int i = 0; i < list_of_acc.size(); i++) {
            account acc = list_of_acc.get(i);
            System.out.println("Счет #" + (i + 1) + " | Название: " + acc.getName() + " | Баланс: " + acc.getBalance()
            );
        }
    }

    public void loadAccounts(String filename) {
        JSONParser parser = new JSONParser();
        if (list_of_acc == null) {
            list_of_acc = new ArrayList<>();
        } else {
            list_of_acc.clear();
        }
        try (FileReader reader = new FileReader(filename)) {
            Object obj = parser.parse(reader);
            JSONArray AccArray = (JSONArray) obj;
            for (Object accountObj : AccArray) {
                JSONObject JsonObj = (JSONObject) accountObj;
                String name = (String) JsonObj.get("name");
                int balance = ((Long) JsonObj.get("balance")).intValue();
                account NewAcc = new account(name, balance);
                list_of_acc.add(NewAcc);
            }

            System.out.println("Загружено " + list_of_acc.size() + " счетов из файла: " + filename);

        } catch (IOException e) {
            System.out.println("Файл " + filename + " не найден или произошла ошибка ввода/вывода.");
            e.printStackTrace();
        } catch (ParseException e) {
            System.out.println("Некорректный формат JSON в файле " + filename + ".");
            e.printStackTrace();
        }
    }

    public void loadTransactions(String filename) {
        JSONParser parser = new JSONParser();
        if (list_of_tr == null) {
            list_of_tr = new ArrayList<>();
        } else {
            list_of_tr.clear();
        }
        try (FileReader reader = new FileReader(filename)) {
            Object obj = parser.parse(reader);
            JSONArray TransArr = (JSONArray) obj;
            for (Object TransObj : TransArr) {
                JSONObject JsonObj = (JSONObject) TransObj;
                String currDate = (String) JsonObj.get("curr_date");
                int sum = ((Long) JsonObj.get("sum")).intValue();
                String typeOperation = (String) JsonObj.get("type_operation");
                String DestName = (String) JsonObj.get("destination");
                String SendName = (String) JsonObj.get("sender");
                account DestAcc = null;
                if (DestName != null && !DestName.equals("null") && !DestName.equals("N/A")) {
                    for (account acc : list_of_acc) {
                        if (acc != null && DestName.equals(acc.getName())) {
                            DestAcc = acc;
                            break;
                        }
                    }
                }
                account SendAcc = null;
                if (SendName != null && !SendName.equals("null") && !SendName.equals("N/A")) {
                    for (account acc : list_of_acc) {
                        if (acc != null && SendName.equals(acc.getName())) {
                            SendAcc = acc;
                            break;
                        }
                    }
                }
                Transaction NewTrans = null;

                if (DestAcc != null && SendAcc != null) {
                    NewTrans = new Transaction(typeOperation, sum, DestAcc, SendAcc);
                } else if (DestAcc != null) {
                    NewTrans = new Transaction(typeOperation, sum, DestAcc);
                } else if (SendAcc != null) {
                    NewTrans = new Transaction(typeOperation, sum, SendAcc);
                }
                if (NewTrans != null) {
                    list_of_tr.add(NewTrans);
                } else {
                    System.out.println("Пропущена транзакция, не удалось найти счета.");
                }
            }
            System.out.println("Загружено " + list_of_tr.size() + " транзакций из файла: " + filename);
        } catch (IOException e) {
            System.out.println("Файл " + filename + " не найден.");
            e.printStackTrace();
        } catch (ParseException e) {
            System.out.println("Некорректный формат JSON в файле " + filename + ".");
            e.printStackTrace();
        }
    }

    public void delete_acc() {
        System.out.println("Введите названия счета, который хотите удалить:");
        Scanner scanner = new Scanner(System.in);
        String name = scanner.nextLine();

        if (list_of_acc == null) {
            System.out.println("Список счетов не инициализирован.");
            return;
        }

        boolean Removed = false;

        for (int i = list_of_acc.size() - 1; i >= 0; i--) {
            account acc = list_of_acc.get(i);

            if (acc == null) continue;


            if (name.equals(acc.getName())) {
                list_of_acc.remove(i);
                Removed = true;
            }
        }

        if (Removed) {
            System.out.println("Счет с названием '" + name + "' успешно удален.");
        } else {
            System.out.println("Счет с названием '" + name + "' не найден.");
        }
    }
}

