package ui;

import model.*;
import service.AgencyService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class MainFrame extends JFrame {
    private AgencyService service;
    private User currentUser;

    // Компоненты UI (Общие)
    private DefaultTableModel objectsTableModel;
    private JTable objectsTable;
    private DefaultTableModel buyersTableModel;
    private JTable buyersTable;

    // Компоненты UI (Поиск)
    private JComboBox<String> searchCriteriaCombo;
    private JTextField searchInputField;
    private DefaultTableModel searchTableModel;

    // Компоненты UI (Юрист)
    private DefaultTableModel legalObjectsTableModel;
    private JTable legalObjectsTable;
    private JTextField rejectionReasonField;
    private JComboBox<String> legalAllObjectsCombo;
    private JComboBox<String> legalBuyersCombo;
    private JTextArea contractDraftArea;

    public MainFrame() {
        this(null);
    }

    public MainFrame(AgencyService existingService) {
        applyModernStyle();

        if (existingService != null) {
            this.service = existingService;
        } else {
            this.service = new AgencyService();
            loadDemoData();
        }

        if (!authenticateUser()) {
            System.exit(0);
        }

        initUI();
        refreshAllTables();
    }

    private void applyModernStyle() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            UIManager.getLookAndFeelDefaults().put("defaultFont", new Font("SansSerif", Font.PLAIN, 14));
            UIManager.put("Table.font", new Font("SansSerif", Font.PLAIN, 14));
            UIManager.put("TableHeader.font", new Font("SansSerif", Font.BOLD, 14));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setSelectionBackground(new Color(184, 207, 229));
        table.setGridColor(Color.LIGHT_GRAY);
    }

    private boolean authenticateUser() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("Логин (realtor / lawyer):"));
        JTextField loginField = new JTextField(15);
        panel.add(loginField);
        panel.add(new JLabel("Пароль (123):"));
        JPasswordField passwordField = new JPasswordField(15);
        panel.add(passwordField);

        while (true) {
            int result = JOptionPane.showConfirmDialog(null, panel, "Вход в CRM", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                String login = loginField.getText().trim();
                String pass = new String(passwordField.getPassword());
                if (login.equals("realtor") && pass.equals("123")) { currentUser = new User(login, pass, Role.REALTOR); return true; }
                else if (login.equals("lawyer") && pass.equals("123")) { currentUser = new User(login, pass, Role.LAWYER); return true; }
                else { JOptionPane.showMessageDialog(null, "Неверный логин или пароль!"); }
            } else { return false; }
        }
    }

    private void initUI() {
        setTitle("CRM Агентства Недвижимости | " + (currentUser.getRole() == Role.REALTOR ? "РИЭЛТОР" : "ЮРИСТ"));
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createMenuBar();

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 14));if (currentUser.getRole() == Role.REALTOR) {
            tabbedPane.addTab(" База объектов", createObjectsPanel());
            tabbedPane.addTab(" База покупателей", createBuyersPanel());
            tabbedPane.addTab(" Поиск объектов", createSearchPanel());
            tabbedPane.addTab(" Архив завершенных сделок", createContractsPanel());
        } else if (currentUser.getRole() == Role.LAWYER) {
            tabbedPane.addTab(" Проверка на юр. чистоту", createLawyerReviewPanel());
            tabbedPane.addTab(" Оцифровка и закрытие сделки", createLawyerContractDraftPanel());
            tabbedPane.addTab(" Архив завершенных сделок", createContractsPanel());
        }

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel);
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu accountMenu = new JMenu("Текущий аккаунт: " + currentUser.getUsername().toUpperCase());
        JMenuItem logoutItem = new JMenuItem("🚪 Выйти на экран логина");

        logoutItem.addActionListener(e -> {
            this.dispose();
            new MainFrame(this.service).setVisible(true);
        });

        accountMenu.add(logoutItem);
        menuBar.add(accountMenu);
        setJMenuBar(menuBar);
    }

    private JPanel createObjectsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton addBtn = new JButton(" Добавить объект");
        JButton deleteBtn = new JButton(" Удалить выбранный");
        topPanel.add(addBtn); topPanel.add(deleteBtn);

        String[] cols = {"ID", "Адрес", "Цена", "Комнат", "Площадь", "ЮР. СТАТУС"};
        objectsTableModel = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; }};
        objectsTable = new JTable(objectsTableModel);
        styleTable(objectsTable);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(objectsTable), BorderLayout.CENTER);

        addBtn.addActionListener(e -> showAddObjectDialog());
        deleteBtn.addActionListener(e -> {
            int row = objectsTable.getSelectedRow();
            if (row >= 0) {
                int id = (int) objectsTableModel.getValueAt(row, 0);
                service.removeObjectById(id);
                refreshAllTables();
            } else { JOptionPane.showMessageDialog(this, "Выберите объект для удаления."); }
        });
        return panel;
    }

    private void showAddObjectDialog() {
        JDialog dialog = new JDialog(this, "Новый объект недвижимости", true);
        dialog.setSize(500, 450); dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(9, 2, 10, 10)); // Увеличено до 9 строк
        ((JPanel)dialog.getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JTextField addressF = new JTextField(); JTextField priceF = new JTextField();
        JTextField roomsF = new JTextField(); JTextField areaF = new JTextField();
        JTextField ownerNameF = new JTextField(); JTextField ownerPhoneF = new JTextField(); JTextField ownerPassF = new JTextField();

        // Поле для загрузки документа (скана)
        JTextField docPathField = new JTextField();
        docPathField.setEditable(false);
        JButton browseBtn = new JButton("Обзор...");browseBtn.addActionListener(ev -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                docPathField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });
        JPanel docPanel = new JPanel(new BorderLayout());
        docPanel.add(docPathField, BorderLayout.CENTER);
        docPanel.add(browseBtn, BorderLayout.EAST);

        dialog.add(new JLabel("Адрес:")); dialog.add(addressF);
        dialog.add(new JLabel("Цена (руб):")); dialog.add(priceF);
        dialog.add(new JLabel("Комнат:")); dialog.add(roomsF);
        dialog.add(new JLabel("Площадь:")); dialog.add(areaF);
        dialog.add(new JLabel("ФИО Собственника:")); dialog.add(ownerNameF);
        dialog.add(new JLabel("Тел. собственника:")); dialog.add(ownerPhoneF);
        dialog.add(new JLabel("Паспорт собст.:")); dialog.add(ownerPassF);
        dialog.add(new JLabel("Скан документов (PDF/IMG):")); dialog.add(docPanel); // Новое поле

        JButton saveBtn = new JButton("Зарегистрировать");
        dialog.add(new JLabel("")); dialog.add(saveBtn);

        saveBtn.addActionListener(e -> {
            try {
                Owner owner = new Owner(ownerNameF.getText(), ownerPhoneF.getText(), ownerPassF.getText());
                RealEstateObject obj = new RealEstateObject(addressF.getText(), Double.parseDouble(priceF.getText()), Integer.parseInt(roomsF.getText()), Double.parseDouble(areaF.getText()), owner);

                // Сохраняем путь к документу сразу при создании объекта
                obj.setDocumentScanPath(docPathField.getText().trim());

                service.addObject(obj);
                refreshAllTables(); dialog.dispose();
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Ошибка ввода числовых данных!"); }
        });
        dialog.setVisible(true);
    }

    private JPanel createBuyersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton addBtn = new JButton(" Добавить покупателя");
        JButton deleteBtn = new JButton(" Удалить выбранного");
        topPanel.add(addBtn); topPanel.add(deleteBtn);

        String[] cols = {"ФИО", "Телефон", "Паспорт", "Бюджет", "Комнат", "Район"};
        buyersTableModel = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; }};
        buyersTable = new JTable(buyersTableModel);
        styleTable(buyersTable);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(buyersTable), BorderLayout.CENTER);

        addBtn.addActionListener(e -> showAddBuyerDialog());
        deleteBtn.addActionListener(e -> {
            int row = buyersTable.getSelectedRow();
            if (row >= 0) {
                String passport = (String) buyersTableModel.getValueAt(row, 2);
                service.removeBuyerByPassport(passport);
                refreshAllTables();
            } else { JOptionPane.showMessageDialog(this, "Выберите покупателя для удаления."); }
        });
        return panel;
    }

    private void showAddBuyerDialog() {
        JDialog dialog = new JDialog(this, "Добавить покупателя", true);
        dialog.setSize(450, 400); dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(7, 2, 10, 10));
        ((JPanel)dialog.getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JTextField nameF = new JTextField(); JTextField phoneF = new JTextField(); JTextField passF = new JTextField();JTextField budgetF = new JTextField(); JTextField roomsF = new JTextField(); JTextField distF = new JTextField();

        dialog.add(new JLabel("ФИО:")); dialog.add(nameF);
        dialog.add(new JLabel("Телефон:")); dialog.add(phoneF);
        dialog.add(new JLabel("Паспорт:")); dialog.add(passF);
        dialog.add(new JLabel("Бюджет:")); dialog.add(budgetF);
        dialog.add(new JLabel("Комнат:")); dialog.add(roomsF);
        dialog.add(new JLabel("Район:")); dialog.add(distF);

        JButton saveBtn = new JButton("Сохранить");
        dialog.add(new JLabel("")); dialog.add(saveBtn);

        saveBtn.addActionListener(ev -> {
            try {
                service.addBuyer(new Buyer(nameF.getText(), phoneF.getText(), passF.getText(), Double.parseDouble(budgetF.getText()), Integer.parseInt(roomsF.getText()), distF.getText()));
                refreshAllTables(); dialog.dispose();
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Ошибка данных!"); }
        });
        dialog.setVisible(true);
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        searchCriteriaCombo = new JComboBox<>(new String[]{"Адрес", "Цена до (руб)", "Кол-во комнат", "Только проверенные (APPROVED)"});
        searchInputField = new JTextField(15);
        JButton searchBtn = new JButton(" Найти объекты");

        top.add(new JLabel("Критерий:")); top.add(searchCriteriaCombo);
        top.add(new JLabel("Значение:")); top.add(searchInputField);
        top.add(searchBtn);

        String[] cols = {"ID", "Адрес", "Цена", "Комнат", "ЮР. СТАТУС"};
        searchTableModel = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; }};
        JTable searchTable = new JTable(searchTableModel);
        styleTable(searchTable);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(searchTable), BorderLayout.CENTER);

        searchCriteriaCombo.addActionListener(e -> {
            boolean isApprovedOnly = searchCriteriaCombo.getSelectedIndex() == 3;
            searchInputField.setEnabled(!isApprovedOnly);
            if (isApprovedOnly) searchInputField.setText("");
        });

        searchBtn.addActionListener(e -> {
            String criteria = (String) searchCriteriaCombo.getSelectedItem();
            String val = searchInputField.getText().trim();
            List<RealEstateObject> res = service.searchObjects(criteria, val);

            searchTableModel.setRowCount(0);
            for (RealEstateObject obj : res) {
                searchTableModel.addRow(new Object[]{obj.getId(), obj.getAddress(), obj.getPrice(), obj.getRooms(), obj.getLegalStatus()});
            }
        });
        return panel;
    }


    private JPanel createLawyerReviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"ID", "Адрес", "Собственник", "Цена", "Юр. Статус", "Причина отказа"};
        legalObjectsTableModel = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; }};
        legalObjectsTable = new JTable(legalObjectsTableModel);
        styleTable(legalObjectsTable);
        panel.add(new JScrollPane(legalObjectsTable), BorderLayout.CENTER);

        JPanel controlPanel = new JPanel(new GridBagLayout());
        controlPanel.setBorder(BorderFactory.createTitledBorder("Верификация документов"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;rejectionReasonField = new JTextField(25);
        JButton openDocBtn = new JButton(" Открыть скан документа");
        JButton approveBtn = new JButton(" Одобрить");
        JButton rejectBtn = new JButton(" Отклонить");

        gbc.gridx = 0; gbc.gridy = 0; controlPanel.add(new JLabel("Действия с документами:"), gbc);
        gbc.gridx = 1; controlPanel.add(openDocBtn, gbc);
        gbc.gridx = 2; controlPanel.add(approveBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 1; controlPanel.add(new JLabel("Причина отказа (если есть):"), gbc);
        gbc.gridx = 1; controlPanel.add(rejectionReasonField, gbc);
        gbc.gridx = 2; controlPanel.add(rejectBtn, gbc);

        panel.add(controlPanel, BorderLayout.SOUTH);

        // КНОПКА ОТКРЫТИЯ ДОКУМЕНТА (ОСНОВНАЯ ФИШКА)
        openDocBtn.addActionListener(e -> {
            int row = legalObjectsTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Выберите объект из таблицы!"); return; }
            int id = (int) legalObjectsTableModel.getValueAt(row, 0);
            RealEstateObject obj = service.getAllObjects().stream().filter(o -> o.getId() == id).findFirst().orElse(null);

            if (obj != null && obj.getDocumentScanPath() != null && !obj.getDocumentScanPath().isEmpty()) {
                try {
                    File file = new File(obj.getDocumentScanPath());
                    if (file.exists()) {
                        // Эта команда открывает файл стандартным приложением на вашем компьютере (PDF-ридер, просмотрщик фото и т.д.)
                        Desktop.getDesktop().open(file);
                    } else {
                        JOptionPane.showMessageDialog(this, "Файл не найден на диске. Путь: " + obj.getDocumentScanPath(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Ошибка при открытии файла: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Риэлтор не прикрепил документ к этому объекту!", "Внимание", JOptionPane.WARNING_MESSAGE);
            }
        });

        // Кнопки Одобрить / Отклонить
        approveBtn.addActionListener(e -> processLegalCheck(true));
        rejectBtn.addActionListener(e -> processLegalCheck(false));
        return panel;
    }

    private void processLegalCheck(boolean approve) {
        int row = legalObjectsTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Выберите объект из таблицы!"); return; }

        int id = (int) legalObjectsTableModel.getValueAt(row, 0);
        RealEstateObject obj = service.getAllObjects().stream().filter(o -> o.getId() == id).findFirst().orElse(null);

        if (obj != null) {
            try {
                // Путь больше не передаем вручную, берем его из объекта, где он уже сохранен
                service.getLegalService().verifyDocuments(obj, approve, rejectionReasonField.getText().trim());
                JOptionPane.showMessageDialog(this, approve ? "Успешно: Объект юридически чист!" : "Объект отклонен!");
                rejectionReasonField.setText("");
                refreshAllTables();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        }
    }

    private JPanel createLawyerContractDraftPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topFormPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        topFormPanel.setBorder(BorderFactory.createTitledBorder("Параметры нового ДКП"));

        legalAllObjectsCombo = new JComboBox<>();legalBuyersCombo = new JComboBox<>();
        JButton generateBtn = new JButton("⚙ Сформировать текст ДКП");

        topFormPanel.add(new JLabel("Выберите объект недвижимости (из всей базы):")); topFormPanel.add(legalAllObjectsCombo);
        topFormPanel.add(new JLabel("Выберите покупателя:")); topFormPanel.add(legalBuyersCombo);
        topFormPanel.add(new JLabel("")); topFormPanel.add(generateBtn);

        contractDraftArea = new JTextArea();
        contractDraftArea.setMargin(new Insets(10, 10, 10, 10));
        contractDraftArea.setFont(new Font("Monospaced", Font.PLAIN, 15));

        JButton saveContractBtn = new JButton("✍ ОЦИФРОВАТЬ И ЗАКРЫТЬ СДЕЛКУ");
        saveContractBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        saveContractBtn.setPreferredSize(new Dimension(0, 50));

        panel.add(topFormPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(contractDraftArea), BorderLayout.CENTER);
        panel.add(saveContractBtn, BorderLayout.SOUTH);

        generateBtn.addActionListener(e -> {
            RealEstateObject obj = getSelectedObjectFromCombo();
            Buyer buyer = getSelectedBuyerFromCombo();
            if (obj != null && buyer != null) {
                if (obj.getLegalStatus() != LegalStatus.APPROVED) {
                    JOptionPane.showMessageDialog(this,
                            "Внимание: Документы на этот объект еще не проверены или отклонены!\nВы не можете составить договор.",
                            "Блокировка действия", JOptionPane.WARNING_MESSAGE);
                    contractDraftArea.setText("ОШИБКА: Документы на квартиру не проверены.\nСделка заблокирована системой.");
                    return;
                }

                contractDraftArea.setText("ДОГОВОР КУПЛИ-ПРОДАЖИ (ОЦИФРОВАННАЯ КОПИЯ)\n\n\n");
                contractDraftArea.append("Собственник: " + obj.getOwner().getFullName() + " | Паспорт: " + obj.getOwner().getPassport() + "\n");
                contractDraftArea.append("Покупатель: " + buyer.getFullName() + " | Паспорт: " + buyer.getPassport() + "\n\n");
                contractDraftArea.append("Предмет договора: " + obj.getAddress() + "\n(Характеристики: Площадь " + obj.getArea() + " кв.м., Комнат: " + obj.getRooms() + ")\n\n");
                contractDraftArea.append("Сумма сделки: " + obj.getPrice() + " руб.\n\n");
                contractDraftArea.append("Юридический статус: Документ верифицирован юридическим отделом и внесен в архив.");
            }
        });

        saveContractBtn.addActionListener(e -> {
            RealEstateObject obj = getSelectedObjectFromCombo();
            Buyer buyer = getSelectedBuyerFromCombo();
            String text = contractDraftArea.getText().trim();

            if (obj != null && buyer != null && !text.isEmpty()) {
                if (obj.getLegalStatus() != LegalStatus.APPROVED) {
                    JOptionPane.showMessageDialog(this, "Критическая ошибка: Нельзя заключить договор с непроверенными документами!", "Ошибка безопасности", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    String fileName = "Archive_DKP_" + obj.getId() + ".txt";
                    File file = new File(fileName);
                    try (PrintWriter out = new PrintWriter(file, StandardCharsets.UTF_8)) { out.println(text); }

                    Contract contract = service.concludeContract(obj, buyer, file.getAbsolutePath());
                    JOptionPane.showMessageDialog(this, "Сделка успешно закрыта!\nФайл архива сохранен: " + file.getAbsolutePath());

                    contractDraftArea.setText("");
                    refreshAllTables();
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage()); }
            } else {
                JOptionPane.showMessageDialog(this, "Пожалуйста, сгенерируйте договор перед сохранением.");
            }
        });
        return panel;
    }private JPanel createContractsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 15));
        area.setMargin(new Insets(10, 10, 10, 10));

        JButton btn = new JButton("🔄 Обновить архив");
        btn.setPreferredSize(new Dimension(0, 40));
        panel.add(btn, BorderLayout.NORTH);
        panel.add(new JScrollPane(area), BorderLayout.CENTER);

        btn.addActionListener(e -> {
            area.setText("=== АРХИВ ОЦИФРОВАННЫХ ДОГОВОРОВ ===\n\n");
            for (Contract c : service.getAllContracts()) {
                area.append("Договор №" + c.getContractNumber() + " | Дата: " + c.getDate() + "\n");
                area.append("Объект: " + c.getObject().getAddress() + "\n");
                area.append("Участники: " + c.getOwner().getFullName() + " -> " + c.getBuyer().getFullName() + "\n");
                area.append("Файл на диске: " + c.getScanPath() + "\n");
                area.append("\n");
            }
            if (service.getAllContracts().isEmpty()) {
                area.append("Архив пуст. Сделок пока не заключалось.");
            }
        });
        return panel;
    }


    private RealEstateObject getSelectedObjectFromCombo() {
        String selStr = (String) legalAllObjectsCombo.getSelectedItem();
        if (selStr == null) return null;
        int id = Integer.parseInt(selStr.split(" - ")[0]);
        return service.getAllObjects().stream().filter(o -> o.getId() == id).findFirst().orElse(null);
    }

    private Buyer getSelectedBuyerFromCombo() {
        int idx = legalBuyersCombo.getSelectedIndex();
        return (idx >= 0) ? service.getAllBuyers().get(idx) : null;
    }

    private void refreshAllTables() {
        if (objectsTableModel != null) {
            objectsTableModel.setRowCount(0);
            for (RealEstateObject o : service.getAllObjects()) objectsTableModel.addRow(new Object[]{o.getId(), o.getAddress(), o.getPrice(), o.getRooms(), o.getArea(), o.getLegalStatus()});
        }
        if (buyersTableModel != null) {
            buyersTableModel.setRowCount(0);
            for (Buyer b : service.getAllBuyers()) buyersTableModel.addRow(new Object[]{b.getFullName(), b.getPhone(), b.getPassport(), b.getMaxBudget(), b.getDesiredRooms(), b.getPreferredDistrict()});
        }
        if (legalObjectsTableModel != null) {
            legalObjectsTableModel.setRowCount(0);
            for (RealEstateObject o : service.getAllObjects()) legalObjectsTableModel.addRow(new Object[]{o.getId(), o.getAddress(), o.getOwner().getFullName(), o.getPrice(), o.getLegalStatus(), o.getRejectionReason()});
        }

        if (legalAllObjectsCombo != null) {
            legalAllObjectsCombo.removeAllItems();
            for (RealEstateObject o : service.getAllObjects()) {
                String statusMark = (o.getLegalStatus() == LegalStatus.APPROVED) ? " [ Одобрено]" : " [ Не проверено]";
                legalAllObjectsCombo.addItem(o.getId() + " - " + o.getAddress() + statusMark);
            }
        }
        if (legalBuyersCombo != null) {
            legalBuyersCombo.removeAllItems();
            for (Buyer b : service.getAllBuyers()) {
                legalBuyersCombo.addItem(b.getFullName());
            }
        }
    }

    private void loadDemoData() {
        Owner o1 = new Owner("Иванов И.И.", "+7-900-111", "1111"); Owner o2 = new Owner("Смирнова А.А.", "+7-900-222", "2222");RealEstateObject obj1 = new RealEstateObject("г. Иркутск, ул. Ленина, 10", 5000000, 2, 55.0, o1);
        RealEstateObject obj2 = new RealEstateObject("г. Иркутск, ул. Мира, 5", 3500000, 1, 38.0, o2);

        // В демо-данных имитируем наличие прикрепленного документа (путь может быть выдуманным)
        obj1.setDocumentScanPath("docs/ivanov_apartment.pdf");
        obj2.setDocumentScanPath("docs/smirnova_house.jpg");

        service.addObject(obj1);
        service.addObject(obj2);
        service.addBuyer(new Buyer("Петров В.В.", "+7-800", "001", 6000000, 2, "Центр"));
        service.addBuyer(new Buyer("Сидоров С.С.", "+7-801", "002", 3000000, 1, "Любой"));
    }
}
