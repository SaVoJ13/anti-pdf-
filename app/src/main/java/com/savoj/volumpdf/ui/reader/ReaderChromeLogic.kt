package com.savoj.volumpdf.ui.reader

/**
 * М1/М2/М3/М5: що видно в читачі. Чиста логіка без Android, щоб її можна було перевірити JVM-тестами.
 *
 * Поза режимом «Редагувати» лишається пігулка сторінки (з лупою пошуку) і одна плаваюча кнопка «Редагувати».
 * Пошук, тема читання, «Сторінки й файл», форми — у меню ⋮ та шторці; нічого не зникає зовсім.
 */
object ReaderChromeLogic {

    /** Що робить «←» (і системне «Назад») у режимі «Редагувати» (рішення Власника 2026-12-03, D6). */
    enum class LeaveEdit {
        /** Режим не активний — одразу виконати дію. */
        NOT_EDITING,
        /** Незбережених об'єктів немає — вийти з редагування без питання. */
        EXIT,
        /** Є незбережені об'єкти — питання «Зберегти / Не зберігати / Скасувати» (скасування лишає в редагуванні). */
        ASK
    }

    fun leaveEdit(placeMode: Boolean, pendingItems: Int): LeaveEdit = when {
        !placeMode -> LeaveEdit.NOT_EDITING
        pendingItems == 0 -> LeaveEdit.EXIT
        else -> LeaveEdit.ASK
    }

    /**
     * Виконує рішення [leaveEdit]: поза редагуванням — лише [then]; без незбережених об'єктів — [exitEdit], потім [then];
     * інакше — [ask] (питання «Зберегти / Не зберігати / Скасувати» саме викликає [then] після вибору).
     */
    fun runLeaveEdit(placeMode: Boolean, pendingItems: Int, exitEdit: () -> Unit, ask: () -> Unit, then: () -> Unit) {
        when (leaveEdit(placeMode, pendingItems)) {
            LeaveEdit.NOT_EDITING -> then()
            LeaveEdit.EXIT -> { exitEdit(); then() }
            LeaveEdit.ASK -> ask()
        }
    }

    /**
     * Плаваюча кнопка «Редагувати» показується лише в чистому читанні: не в режимі «Редагувати» (там темна
     * панель), не коли документ не відкрився і не під час текстового пошуку (пігулка теж ховається).
     */
    fun showEditFab(placeMode: Boolean, openFailed: Boolean, searchActive: Boolean): Boolean =
        !placeMode && !openFailed && !searchActive

    /** Стан пошуку змінився відносно того, з яким останній раз рахували видимість: треба перерахувати. */
    fun needsChromeRefresh(lastApplied: Boolean, current: Boolean): Boolean = lastApplied != current

    /**
     * R1 (D-1): після «Зберегти зміни» запускати вибір файлу для копії лише коли збереження було на місці.
     * Якщо зміни збережено в нову копію (NEW_COPY / «лише копіювати»), поточним документом уже стала ця копія
     * (змінився uri), і другий вибір файлу був би зайвим.
     */
    fun shouldLaunchCopyAfterSave(uriBeforeSave: String?, uriAfterSave: String?): Boolean =
        uriBeforeSave != null && uriBeforeSave == uriAfterSave

    /**
     * Макет 05: кнопка «Редагувати» стоїть в одному ряду з пігулкою сторінки (пігулка ліворуч, кнопка праворуч),
     * лише коли обидві вміщуються без накладання; інакше кнопка піднімається над пігулкою. Усі значення в px.
     */
    fun fabSharesRow(containerWidth: Int, pillWidth: Int, fabWidth: Int, edge: Int, gap: Int): Boolean =
        pillWidth > 0 && fabWidth > 0 && edge + pillWidth + gap + fabWidth + edge <= containerWidth

    /** Видимість пунктів верхньої панелі й меню ⋮. */
    data class MenuState(
        /** «Зберегти» у режимі «Редагувати» видно завжди (R1). */
        val placeSave: Boolean,
        /** «Зберегти» активне лише за незбережених змін; без змін — сіре. */
        val placeSaveEnabled: Boolean,
        /** «+» у верхній панелі лише в режимі «Редагувати»; у читанні ці дії в «Сторінки й файл». */
        val add: Boolean,
        /** «Тема читання»: одне місце, меню ⋮, завжди. */
        val readingTheme: Boolean,
        /** Пошук у меню ⋮ лише коли пігулки немає (режим «Редагувати»); у читанні це лупа в пігулці. */
        val searchInOverflow: Boolean,
        val forms: Boolean,
        /** «Зберегти копію» (R1): для будь-якого відкритого документа, також у режимі «Редагувати». */
        val saveCopy: Boolean,
        /** «Друкувати» (R1): для відкритого документа, також у режимі «Редагувати». */
        val print: Boolean,
        /** Решта пунктів: обране, поділитися, «Сторінки й файл», організатор, відомості. */
        val documentActions: Boolean,
        /** Макет 05: «Форми», «Тема читання», «Сторінки й файл» — іконками у верхній панелі (лише в читанні). */
        val quickIcons: Boolean,
    )

    fun menuState(
        placeMode: Boolean,
        hasUnsaved: Boolean,
        formFieldCount: Int,
        readOnlyDocument: Boolean,
        openFailed: Boolean,
    ): MenuState {
        if (openFailed) {
            return MenuState(false, false, false, false, false, false, false, false, false, false)
        }
        return MenuState(
            placeSave = placeMode,
            placeSaveEnabled = placeMode && hasUnsaved,
            add = placeMode,
            readingTheme = true,
            searchInOverflow = placeMode,
            forms = formFieldCount > 0,
            saveCopy = true,
            print = true,
            documentActions = true,
            quickIcons = !placeMode,
        )
    }
}
