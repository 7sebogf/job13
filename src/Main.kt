import java.io.File

data class Contact(
    val id: Int,
    val name: String,
    val phone: String,
    val email: String,
    val group: String,
    val notes: String = ""
)

data class ContactGroup(
    val name: String,
    val description: String
)

class ContactManager {
    private val contacts = mutableListOf<Contact>()
    private val groups = mutableListOf<ContactGroup>()
    private val contactsFile = File("contacts.txt")
    private val groupsFile = File("groups.txt")
    private var nextId = 1

    init {
        loadGroups()
        loadContacts()
    }

    // Контакты
    fun addContact(name: String, phone: String, email: String, group: String, notes: String = "") {
        if (!isValidEmail(email)) {
            println("Ошибка: неверный формат email")
            return
        }
        if (!isValidPhone(phone)) {
            println("Ошибка: неверный формат телефона")
            return
        }
        contacts.add(Contact(nextId++, name, phone, email, group, notes))
        saveContacts()
        println("Контакт добавлен!")
    }

    fun editContact(id: Int, name: String, phone: String, email: String, group: String, notes: String) {
        val contact = contacts.find { it.id == id }
        if (contact != null) {
            contacts[contacts.indexOf(contact)] = contact.copy(
                name = name, phone = phone, email = email, group = group, notes = notes
            )
            saveContacts()
            println("Контакт обновлен!")
        } else {
            println("Контакт не найден")
        }
    }

    fun deleteContact(id: Int) {
        contacts.removeAll { it.id == id }
        saveContacts()
        println("Контакт удален!")
    }

    fun showAllContacts() {
        if (contacts.isEmpty()) {
            println("Контактов нет")
            return
        }
        contacts.forEach(::printContact)
    }

    fun searchContacts(name: String? = null, phone: String? = null, group: String? = null) {
        val results = contacts.filter {
            (name == null || it.name.contains(name, true)) &&
                    (phone == null || it.phone.contains(phone)) &&
                    (group == null || it.group.equals(group, true))
        }
        if (results.isEmpty()) println("Контакты не найдены") else results.forEach(::printContact)
    }

    // Группы
    fun addGroup(name: String, description: String) {
        if (groups.any { it.name.equals(name, true) }) {
            println("Группа уже существует")
            return
        }
        groups.add(ContactGroup(name, description))
        saveGroups()
        println("Группа создана!")
    }

    fun showGroups() {
        if (groups.isEmpty()) {
            println("Групп нет")
            return
        }
        groups.forEach { println("${it.name} - ${it.description} (${contacts.count { c -> c.group == it.name }})") }
    }

    fun deleteGroup(name: String) {
        if (contacts.any { it.group == name }) {
            println("Нельзя удалить группу с контактами")
            return
        }
        groups.removeAll { it.name == name }
        saveGroups()
        println("Группа удалена!")
    }

    // Экспорт
    fun exportGroup(groupName: String) {
        val groupContacts = contacts.filter { it.group == groupName }
        if (groupContacts.isEmpty()) {
            println("В группе нет контактов")
            return
        }
        val exportFile = File("${groupName}_contacts.txt")
        exportFile.writeText(groupContacts.joinToString("\n") {
            "${it.name}|${it.phone}|${it.email}|${it.notes}"
        })
        println("Экспортировано ${groupContacts.size} контактов в ${exportFile.name}")
    }

    // Импорт
    fun importContacts(fileName: String) {
        val file = File(fileName)
        if (!file.exists()) {
            println("Файл не найден")
            return
        }
        var imported = 0
        file.readLines().forEach { line ->
            val parts = line.split("|")
            if (parts.size >= 4) {
                addContact(parts[0], parts[1], parts[2], "Импорт", parts.getOrElse(3) { "" })
                imported++
            }
        }
        println("Импортировано $imported контактов")
    }

    // Валидация
    private fun isValidEmail(email: String): Boolean {
        return email.contains("@") && email.contains(".")
    }

    private fun isValidPhone(phone: String): Boolean {
        return phone.length >= 10 && phone.any { it.isDigit() }
    }

    // Сохранение/загрузка
    private fun saveContacts() {
        contactsFile.writeText(contacts.joinToString("\n") {
            "${it.id}|${it.name}|${it.phone}|${it.email}|${it.group}|${it.notes}"
        })
    }

    private fun loadContacts() {
        if (contactsFile.exists()) {
            contactsFile.readLines().forEach { line ->
                val parts = line.split("|")
                if (parts.size == 6) {
                    val contact = Contact(parts[0].toInt(), parts[1], parts[2], parts[3], parts[4], parts[5])
                    contacts.add(contact)
                    if (contact.id >= nextId) nextId = contact.id + 1
                }
            }
        }
    }

    private fun saveGroups() {
        groupsFile.writeText(groups.joinToString("\n") { "${it.name}|${it.description}" })
    }

    private fun loadGroups() {
        if (groupsFile.exists()) {
            groupsFile.readLines().forEach { line ->
                val parts = line.split("|")
                if (parts.size == 2) groups.add(ContactGroup(parts[0], parts[1]))
            }
        }
    }

    private fun printContact(contact: Contact) {
        println("""
            ID: ${contact.id}
            Имя: ${contact.name}
            Телефон: ${contact.phone}
            Email: ${contact.email}
            Группа: ${contact.group}
            Заметки: ${contact.notes}
            ---
        """.trimIndent())
    }
}

fun main() {
    val cm = ContactManager()
    val scanner = java.util.Scanner(System.`in`)

    while (true) {
        println("""
            === КОНТАКТЫ ===
            1. Все контакты
            2. Добавить контакт
            3. Поиск контакта
            4. Управление группами
            5. Экспорт группы
            6. Импорт контактов
            0. Выход
        """.trimIndent())

        when (scanner.nextLine()) {
            "1" -> cm.showAllContacts()
            "2" -> {
                print("Имя: "); val name = scanner.nextLine()
                print("Телефон: "); val phone = scanner.nextLine()
                print("Email: "); val email = scanner.nextLine()
                print("Группа: "); val group = scanner.nextLine()
                print("Заметки: "); val notes = scanner.nextLine()
                cm.addContact(name, phone, email, group, notes)
            }
            "3" -> {
                print("Имя: "); val name = scanner.nextLine().takeIf { it.isNotBlank() }
                print("Телефон: "); val phone = scanner.nextLine().takeIf { it.isNotBlank() }
                print("Группа: "); val group = scanner.nextLine().takeIf { it.isNotBlank() }
                cm.searchContacts(name, phone, group)
            }
            "4" -> {
                println("1. Создать группу\n2. Список групп\n3. Удалить группу")
                when (scanner.nextLine()) {
                    "1" -> {
                        print("Название: "); val name = scanner.nextLine()
                        print("Описание: "); val desc = scanner.nextLine()
                        cm.addGroup(name, desc)
                    }
                    "2" -> cm.showGroups()
                    "3" -> {
                        print("Название группы: "); val name = scanner.nextLine()
                        cm.deleteGroup(name)
                    }
                }
            }
            "5" -> {
                print("Название группы: "); val group = scanner.nextLine()
                cm.exportGroup(group)
            }
            "6" -> {
                print("Имя файла: "); val file = scanner.nextLine()
                cm.importContacts(file)
            }
            "0" -> return
        }
        println()
    }
}