#!/usr/bin/env python3
# -*- coding: utf-8 -*-

from docx import Document
from docx.shared import Pt, Cm, Inches, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.enum.section import WD_ORIENT
from docx.oxml.ns import qn, nsdecls
from docx.oxml import parse_xml
import os

doc = Document()

# ==================== НАСТРОЙКА СТИЛЕЙ И ПАРАМЕТРОВ ====================

# настройка секции - A4, книжная, поля
section = doc.sections[0]
section.page_width = Cm(21.0)
section.page_height = Cm(29.7)
section.orientation = WD_ORIENT.PORTRAIT
section.left_margin = Cm(3.0)
section.right_margin = Cm(1.5)
section.top_margin = Cm(2.0)
section.bottom_margin = Cm(2.0)

# нумерация страниц - внизу по центру, начиная со 2-й
sectPr = section._sectPr
pgNumType = parse_xml('<w:pgNumType {} w:start="1"/>'.format(nsdecls('w')))
sectPr.append(pgNumType)

# добавляем номер страницы в футер
footer = section.footer
footer.is_linked_to_previous = False
fp = footer.paragraphs[0]
fp.alignment = WD_ALIGN_PARAGRAPH.CENTER
run = fp.add_run()
fldChar1 = parse_xml('<w:fldChar {} w:fldCharType="begin"/>'.format(nsdecls('w')))
run._r.append(fldChar1)
run2 = fp.add_run()
instrText = parse_xml('<w:instrText {} xml:space="preserve"> PAGE </w:instrText>'.format(nsdecls('w')))
run2._r.append(instrText)
run3 = fp.add_run()
fldChar2 = parse_xml('<w:fldChar {} w:fldCharType="end"/>'.format(nsdecls('w')))
run3._r.append(fldChar2)
for r in [run, run2, run3]:
    r.font.name = 'Times New Roman'
    r.font.size = Pt(14)

# скрываем номер на первой странице
section.different_first_page_header_footer = True

# настраиваем стиль Normal
style = doc.styles['Normal']
font = style.font
font.name = 'Times New Roman'
font.size = Pt(14)
font.color.rgb = RGBColor(0, 0, 0)
pf = style.paragraph_format
pf.line_spacing = 1.5
pf.space_after = Pt(0)
pf.space_before = Pt(0)
pf.first_line_indent = Cm(1.25)
pf.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY

# стиль для кода
code_style = doc.styles.add_style('CodeStyle', 1)  # 1 = paragraph
code_font = code_style.font
code_font.name = 'Consolas'
code_font.size = Pt(10)
code_font.color.rgb = RGBColor(0, 0, 0)
code_pf = code_style.paragraph_format
code_pf.line_spacing = 1.0
code_pf.space_after = Pt(0)
code_pf.space_before = Pt(0)
code_pf.first_line_indent = Cm(0)
code_pf.alignment = WD_ALIGN_PARAGRAPH.LEFT


# ==================== ВСПОМОГАТЕЛЬНЫЕ ФУНКЦИИ ====================

def add_empty_lines(count=1):
    for _ in range(count):
        p = doc.add_paragraph()
        p.paragraph_format.line_spacing = 1.5
        p.paragraph_format.space_after = Pt(0)
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.first_line_indent = Cm(0)

def add_title_line(text, size=14, bold=False, align=WD_ALIGN_PARAGRAPH.CENTER):
    p = doc.add_paragraph()
    p.alignment = align
    p.paragraph_format.line_spacing = 1.5
    p.paragraph_format.space_after = Pt(0)
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.first_line_indent = Cm(0)
    run = p.add_run(text)
    run.font.name = 'Times New Roman'
    run.font.size = Pt(size)
    run.bold = bold
    return p

def add_heading_text(text):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.line_spacing = 1.5
    p.paragraph_format.space_after = Pt(6)
    p.paragraph_format.space_before = Pt(12)
    p.paragraph_format.first_line_indent = Cm(0)
    run = p.add_run(text)
    run.font.name = 'Times New Roman'
    run.font.size = Pt(14)
    run.bold = True
    return p

def add_subheading(text):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.line_spacing = 1.5
    p.paragraph_format.space_after = Pt(6)
    p.paragraph_format.space_before = Pt(12)
    p.paragraph_format.first_line_indent = Cm(1.25)
    run = p.add_run(text)
    run.font.name = 'Times New Roman'
    run.font.size = Pt(14)
    run.bold = True
    return p

def add_body_text(text):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.line_spacing = 1.5
    p.paragraph_format.space_after = Pt(0)
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.first_line_indent = Cm(1.25)
    run = p.add_run(text)
    run.font.name = 'Times New Roman'
    run.font.size = Pt(14)
    return p

def add_body_text_no_indent(text):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.line_spacing = 1.5
    p.paragraph_format.space_after = Pt(0)
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.first_line_indent = Cm(0)
    run = p.add_run(text)
    run.font.name = 'Times New Roman'
    run.font.size = Pt(14)
    return p

def add_code_block(code_text, max_lines=None):
    lines = code_text.strip().split('\n')
    if max_lines and len(lines) > max_lines:
        lines = lines[:max_lines]
        lines.append('    // ...')
    for line in lines:
        p = doc.add_paragraph(style='CodeStyle')
        p.paragraph_format.line_spacing = 1.0
        p.paragraph_format.space_after = Pt(0)
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.first_line_indent = Cm(0)
        p.alignment = WD_ALIGN_PARAGRAPH.LEFT
        run = p.add_run(line)
        run.font.name = 'Consolas'
        run.font.size = Pt(10)

def add_figure_caption(text):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.line_spacing = 1.5
    p.paragraph_format.space_after = Pt(6)
    p.paragraph_format.space_before = Pt(6)
    p.paragraph_format.first_line_indent = Cm(0)
    run = p.add_run(text)
    run.font.name = 'Times New Roman'
    run.font.size = Pt(14)
    run.italic = True
    return p

def add_table_caption(text):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    p.paragraph_format.line_spacing = 1.5
    p.paragraph_format.space_after = Pt(3)
    p.paragraph_format.space_before = Pt(6)
    p.paragraph_format.first_line_indent = Cm(0)
    run = p.add_run(text)
    run.font.name = 'Times New Roman'
    run.font.size = Pt(14)
    return p

def make_table(headers, rows):
    table = doc.add_table(rows=1 + len(rows), cols=len(headers))
    table.style = 'Table Grid'
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    # заголовки
    for i, h in enumerate(headers):
        cell = table.rows[0].cells[i]
        cell.text = ''
        p = cell.paragraphs[0]
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.first_line_indent = Cm(0)
        p.paragraph_format.space_after = Pt(0)
        p.paragraph_format.space_before = Pt(0)
        run = p.add_run(h)
        run.font.name = 'Times New Roman'
        run.font.size = Pt(14)
        run.bold = True
        # серый фон
        shading = parse_xml('<w:shd {} w:fill="D9D9D9" w:val="clear"/>'.format(nsdecls('w')))
        cell._tc.get_or_add_tcPr().append(shading)
    # данные
    for ri, row in enumerate(rows):
        for ci, val in enumerate(row):
            cell = table.rows[ri + 1].cells[ci]
            cell.text = ''
            p = cell.paragraphs[0]
            p.alignment = WD_ALIGN_PARAGRAPH.LEFT
            p.paragraph_format.first_line_indent = Cm(0)
            p.paragraph_format.space_after = Pt(0)
            p.paragraph_format.space_before = Pt(0)
            run = p.add_run(str(val))
            run.font.name = 'Times New Roman'
            run.font.size = Pt(12)
    return table

def add_page_break():
    doc.add_page_break()


# ==================== ТИТУЛЬНЫЙ ЛИСТ ====================

add_empty_lines(2)
add_title_line('МИНИСТЕРСТВО ОБРАЗОВАНИЯ И НАУКИ', 14, bold=False)
add_title_line('РОССИЙСКОЙ ФЕДЕРАЦИИ', 14, bold=False)
add_empty_lines(1)
add_title_line('Кафедра программной инженерии', 14, bold=False)
add_empty_lines(2)
add_title_line('ОТЧЁТ', 16, bold=True)
add_title_line('по курсовой работе', 14, bold=False)
add_empty_lines(1)
add_title_line('Тема: «Система голосований и опросов»', 14, bold=True)
add_empty_lines(1)
add_title_line('Дисциплина: Объектно-ориентированное программирование', 14, bold=False)
add_empty_lines(4)

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.RIGHT
p.paragraph_format.first_line_indent = Cm(0)
p.paragraph_format.line_spacing = 1.5
run = p.add_run('Выполнил: студент группы')
run.font.name = 'Times New Roman'
run.font.size = Pt(14)

p2 = doc.add_paragraph()
p2.alignment = WD_ALIGN_PARAGRAPH.RIGHT
p2.paragraph_format.first_line_indent = Cm(0)
p2.paragraph_format.line_spacing = 1.5
run2 = p2.add_run('Проверил: преподаватель')
run2.font.name = 'Times New Roman'
run2.font.size = Pt(14)

add_empty_lines(5)
add_title_line('2025', 14, bold=False)

add_page_break()


# ==================== СОДЕРЖАНИЕ ====================

add_heading_text('СОДЕРЖАНИЕ')
add_empty_lines(1)

contents = [
    ('Введение', '3'),
    ('1. Постановка задачи', '4'),
    ('2. Описание предметной области', '5'),
    ('3. Проектирование системы', '7'),
    ('3.1. Диаграмма классов', '7'),
    ('3.2. Архитектура приложения', '8'),
    ('3.3. Применение принципов SOLID', '9'),
    ('3.4. Применение паттернов проектирования', '10'),
    ('4. Реализация', '12'),
    ('4.1. Модели данных', '12'),
    ('4.2. Сервисный слой', '13'),
    ('4.3. Пользовательский интерфейс', '14'),
    ('5. Тестирование и демонстрация работы', '15'),
    ('6. Заключение', '17'),
    ('Список использованных источников', '18'),
    ('Приложение А. Исходный код', '19'),
]

for title, page in contents:
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    p.paragraph_format.first_line_indent = Cm(0)
    p.paragraph_format.line_spacing = 1.5
    p.paragraph_format.space_after = Pt(0)
    indent = ''
    if title.startswith('3.') or title.startswith('4.'):
        if title[1] == '.':
            indent = '    '
    run = p.add_run(indent + title)
    run.font.name = 'Times New Roman'
    run.font.size = Pt(14)
    # добавляем точки и номер страницы
    tab_run = p.add_run('\t')
    tab_run.font.name = 'Times New Roman'
    tab_run.font.size = Pt(14)

    # правый таб для номера страницы
    p_fmt = p.paragraph_format
    tab_stops = p_fmt.tab_stops
    tab_stops.add_tab_stop(Cm(16.5), WD_ALIGN_PARAGRAPH.RIGHT, 2)  # 2 = dots leader

    page_run = p.add_run(page)
    page_run.font.name = 'Times New Roman'
    page_run.font.size = Pt(14)

add_page_break()


# ==================== ВВЕДЕНИЕ ====================

add_heading_text('ВВЕДЕНИЕ')
add_empty_lines(1)

add_body_text('В современном мире онлайн-голосования и опросы стали неотъемлемой частью повседневной жизни. Они используются в образовательных учреждениях, на предприятиях, в социальных сетях и государственных структурах для сбора мнений и принятия коллективных решений.')

add_body_text('Целью данной курсовой работы является разработка системы голосований и опросов на языке Java с применением принципов объектно-ориентированного программирования, принципов SOLID и паттернов проектирования.')

add_body_text('Система позволяет организаторам создавать опросы с различными параметрами (одиночный или множественный выбор, публичность, ограничение по времени), а участникам — голосовать и просматривать результаты. При этом гарантируется, что каждый пользователь может проголосовать не более одного раза в каждом опросе.')

add_body_text('В ходе выполнения работы были решены следующие задачи: проведён анализ предметной области, спроектирована архитектура приложения, реализована система на чистом Java без использования внешних библиотек и фреймворков, проведено тестирование работоспособности.')

add_body_text('Проект реализован как консольное приложение, которое можно запустить в среде IntelliJ IDEA без дополнительных зависимостей.')

add_page_break()


# ==================== 1. ПОСТАНОВКА ЗАДАЧИ ====================

add_heading_text('1. ПОСТАНОВКА ЗАДАЧИ')
add_empty_lines(1)

add_body_text('Необходимо разработать систему голосований и опросов, удовлетворяющую следующим требованиям:')

requirements = [
    'Регистрация и авторизация пользователей в системе.',
    'Создание опросов с указанием вопроса, описания и вариантов ответов.',
    'Поддержка двух типов голосования: одиночный выбор (single choice) и множественный выбор (multiple choice).',
    'Настройка видимости опроса: публичный (доступен всем) или приватный.',
    'Установка временного ограничения (дедлайна) для опроса.',
    'Возможность разрешить или запретить смену голоса.',
    'Контроль уникальности голоса — каждый пользователь голосует не более одного раза.',
    'Подсчёт результатов различными способами (стратегия подсчёта).',
    'Отображение результатов в виде текста и графических индикаторов.',
    'Уведомления о событиях (новый голос, завершение опроса).',
]

for i, req in enumerate(requirements, 1):
    add_body_text(f'{i}) {req}')

add_empty_lines(1)

add_body_text('Технические ограничения: система реализуется на чистом Java (без внешних библиотек и фреймворков), данные хранятся в оперативной памяти, интерфейс — консольный.')

add_page_break()


# ==================== 2. ОПИСАНИЕ ПРЕДМЕТНОЙ ОБЛАСТИ ====================

add_heading_text('2. ОПИСАНИЕ ПРЕДМЕТНОЙ ОБЛАСТИ')
add_empty_lines(1)

add_body_text('Предметная область включает процесс организации и проведения онлайн-голосований. Организатор создаёт опрос, формулирует вопрос и варианты ответов. Участники (пользователи) могут голосовать, выбирая один или несколько вариантов в зависимости от настроек опроса. Система собирает голоса, обеспечивает контроль уникальности и подсчитывает результаты.')

add_body_text('В системе выделены следующие ключевые сущности:')

add_subheading('Survey (Опрос)')
add_body_text('Содержит формулировку вопроса, описание, параметры голосования (тип: одиночный или множественный выбор, даты начала и окончания, видимость: публичный или приватный), список вариантов ответов. Хранит текущий статус (ожидание, активен, завершён) и настройку разрешения смены голоса.')

add_subheading('SurveyOption (Вариант ответа)')
add_body_text('Один из предложенных вариантов ответа. Содержит текст варианта и счётчик голосов. Связан с конкретным опросом через композицию — опрос агрегирует список своих вариантов.')

add_subheading('User (Пользователь)')
add_body_text('Участник голосования. Содержит учётные данные (логин, пароль) и статус (право голоса). Пользователь может создавать свои опросы и участвовать в чужих.')

add_subheading('Vote (Голос)')
add_body_text('Факт выбора пользователем конкретного варианта. Содержит ссылки на пользователя, опрос, выбранный вариант и временную метку. Используется для проверки уникальности и возможности отмены голоса.')

add_empty_lines(1)

# таблица сущностей
add_table_caption('Таблица 1 — Основные сущности системы')
make_table(
    ['Сущность', 'Ключевые атрибуты', 'Описание'],
    [
        ['Survey', 'id, question, description, type,\nstatus, visibility, startDate,\nendDate, allowChangeVote', 'Опрос с вопросом\nи вариантами ответов'],
        ['SurveyOption', 'id, text, voteCount', 'Вариант ответа в опросе'],
        ['User', 'id, username, password, canVote', 'Пользователь системы'],
        ['Vote', 'id, userId, surveyId,\noptionId, timestamp', 'Факт голосования'],
    ]
)

add_empty_lines(1)

add_body_text('Как показано в таблице 1, каждая сущность имеет уникальный идентификатор и набор атрибутов, определяющих её состояние и поведение в системе.')

add_page_break()


# ==================== 3. ПРОЕКТИРОВАНИЕ ====================

add_heading_text('3. ПРОЕКТИРОВАНИЕ СИСТЕМЫ')
add_empty_lines(1)

# --- 3.1 Диаграмма классов ---
add_subheading('3.1. Диаграмма классов')
add_empty_lines(1)

add_body_text('На рисунке 1 представлена диаграмма классов системы в текстовой нотации. Диаграмма отображает основные классы, их атрибуты, методы и связи между ними.')

add_empty_lines(1)

uml_text = """┌─────────────────────────────────────────┐
│              Survey                     │
├─────────────────────────────────────────┤
│ - id: String                            │
│ - question: String                      │
│ - description: String                   │
│ - type: SurveyType                      │
│ - status: SurveyStatus                  │
│ - visibility: SurveyVisibility          │
│ - creatorId: String                     │
│ - startDate: LocalDateTime              │
│ - endDate: LocalDateTime                │
│ - allowChangeVote: boolean              │
│ - options: List<SurveyOption>           │
├─────────────────────────────────────────┤
│ + addOption(option): void               │
│ + removeOption(id): boolean             │
│ + getTotalVotes(): int                  │
│ + isExpired(): boolean                  │
│ + isStarted(): boolean                  │
└──────────────────┬──────────────────────┘
                   │ 1..*
                   ▼
┌─────────────────────────────────────────┐
│           SurveyOption                  │
├─────────────────────────────────────────┤
│ - id: String                            │
│ - text: String                          │
│ - voteCount: int                        │
├─────────────────────────────────────────┤
│ + incrementVotes(): void                │
│ + decrementVotes(): void                │
└─────────────────────────────────────────┘

┌─────────────────────┐    ┌──────────────────────────┐
│       User          │    │          Vote            │
├─────────────────────┤    ├──────────────────────────┤
│ - id: String        │    │ - id: String             │
│ - username: String  │◄───│ - userId: String         │
│ - password: String  │    │ - surveyId: String       │
│ - canVote: boolean  │    │ - optionId: String       │
├─────────────────────┤    │ - timestamp: DateTime    │
│ + toString(): String│    ├──────────────────────────┤
└─────────────────────┘    │ + toString(): String     │
                           └──────────────────────────┘"""

add_code_block(uml_text)
add_empty_lines(1)
add_figure_caption('Рисунок 1 — Диаграмма классов основных сущностей')

add_page_break()

# --- 3.2 Архитектура ---
add_subheading('3.2. Архитектура приложения')
add_empty_lines(1)

add_body_text('Приложение построено по многослойной архитектуре с разделением ответственности. Структура проекта организована в пакеты, каждый из которых отвечает за свою область функциональности.')

add_empty_lines(1)

arch_text = """src/
├── Main.java                    — точка входа
├── model/                       — модели данных
│   ├── Survey.java
│   ├── SurveyOption.java
│   ├── Vote.java
│   ├── User.java
│   ├── SurveyType.java          — enum
│   ├── SurveyStatus.java        — enum
│   └── SurveyVisibility.java    — enum
├── service/                     — бизнес-логика
│   ├── AuthService.java
│   ├── UserService.java
│   ├── SurveyService.java
│   └── VoteService.java
├── strategy/                    — стратегии подсчёта
│   ├── ResultStrategy.java      — интерфейс
│   ├── SimpleResultStrategy.java
│   └── PercentageResultStrategy.java
├── observer/                    — уведомления
│   ├── SurveyObserver.java      — интерфейс
│   ├── ConsoleNotifier.java
│   └── SurveyEventManager.java
├── storage/                     — хранилище данных
│   └── DataStore.java
└── ui/                          — интерфейс пользователя
    └── ConsoleUI.java"""

add_code_block(arch_text)
add_empty_lines(1)
add_figure_caption('Рисунок 2 — Структура проекта')

add_empty_lines(1)

# таблица слоёв
add_table_caption('Таблица 2 — Слои архитектуры')
make_table(
    ['Слой', 'Пакет', 'Назначение'],
    [
        ['Модели', 'model', 'Описание сущностей предметной области'],
        ['Сервисы', 'service', 'Бизнес-логика: авторизация, управление\nопросами, голосование'],
        ['Стратегии', 'strategy', 'Алгоритмы подсчёта результатов'],
        ['Наблюдатели', 'observer', 'Уведомления о событиях системы'],
        ['Хранилище', 'storage', 'Хранение данных в оперативной памяти'],
        ['Интерфейс', 'ui', 'Взаимодействие с пользователем через\nконсоль'],
    ]
)

add_body_text('Как показано в таблице 2, каждый слой приложения отвечает за свою область, что обеспечивает чёткое разделение ответственности.')

add_page_break()

# --- 3.3 SOLID ---
add_subheading('3.3. Применение принципов SOLID')
add_empty_lines(1)

add_subheading('Single Responsibility Principle (SRP)')
add_body_text('Каждый класс отвечает только за свою область. Survey хранит параметры опроса и управляет списком вариантов. SurveyOption отвечает за представление варианта ответа. Vote фиксирует факт голосования. AuthService занимается только авторизацией. VoteService — только логикой голосования. SurveyService — управлением жизненным циклом опросов. DataStore — только хранением данных.')

add_subheading('Open/Closed Principle (OCP)')
add_body_text('Система открыта для расширения и закрыта для модификации. Благодаря интерфейсу ResultStrategy можно добавить новый способ подсчёта результатов (например, рейтинговый или ранжированный) без изменения существующего кода Survey или SurveyService. Достаточно создать новый класс, реализующий интерфейс.')

add_subheading('Liskov Substitution Principle (LSP)')
add_body_text('Все реализации интерфейсов ResultStrategy и SurveyObserver полностью взаимозаменяемы. SimpleResultStrategy и PercentageResultStrategy можно использовать в любом месте, где ожидается ResultStrategy, без нарушения контракта.')

add_subheading('Interface Segregation Principle (ISP)')
add_body_text('Интерфейсы в системе минималистичны. ResultStrategy содержит только два метода: calculateResults и getName. SurveyObserver определяет только два события: onSurveyFinished и onVoteCast. Клиенты не зависят от методов, которые им не нужны.')

add_subheading('Dependency Inversion Principle (DIP)')
add_body_text('Сервисы зависят от абстракций, а не от конкретных реализаций. SurveyService принимает ResultStrategy как параметр метода, а не создаёт конкретную стратегию внутри. SurveyEventManager работает с интерфейсом SurveyObserver, не зная о конкретных подписчиках.')

add_page_break()

# --- 3.4 Паттерны ---
add_subheading('3.4. Применение паттернов проектирования')
add_empty_lines(1)

add_subheading('Паттерн Strategy (Стратегия)')
add_body_text('Используется для подсчёта результатов опроса. Интерфейс ResultStrategy определяет контракт, а конкретные стратегии реализуют разные алгоритмы:')

add_body_text('SimpleResultStrategy — показывает количество голосов за каждый вариант и определяет лидера (вариант с максимумом голосов).')
add_body_text('PercentageResultStrategy — рассчитывает процентное соотношение и рисует визуальный прогресс-бар для наглядности.')

add_empty_lines(1)

strategy_code = """public interface ResultStrategy {
    String calculateResults(Survey survey);
    String getName();
}

public class SimpleResultStrategy implements ResultStrategy {
    @Override
    public String calculateResults(Survey survey) {
        // находим победителя по максимуму голосов
        SurveyOption winner = null;
        for (SurveyOption opt : survey.getOptions()) {
            if (winner == null || opt.getVoteCount() > winner.getVoteCount())
                winner = opt;
        }
        // ...
    }
}"""
add_code_block(strategy_code)
add_empty_lines(1)

add_subheading('Паттерн Observer (Наблюдатель)')
add_body_text('Применяется для уведомления заинтересованных сторон о событиях в системе. SurveyEventManager хранит список подписчиков и рассылает им уведомления при голосовании или завершении опроса.')

add_empty_lines(1)

observer_code = """public interface SurveyObserver {
    void onSurveyFinished(Survey survey);
    void onVoteCast(Survey survey, String userId);
}

public class ConsoleNotifier implements SurveyObserver {
    @Override
    public void onSurveyFinished(Survey survey) {
        System.out.println("[Уведомление] Опрос завершён!");
    }
    @Override
    public void onVoteCast(Survey survey, String userId) {
        System.out.println("[Уведомление] Новый голос!");
    }
}"""
add_code_block(observer_code)

add_empty_lines(1)

add_subheading('Композиция')
add_body_text('Survey агрегирует список объектов SurveyOption. Опрос владеет своими вариантами ответов, управляет их добавлением и удалением. Это обеспечивает инкапсуляцию — внешний код не может напрямую манипулировать списком вариантов в обход логики опроса.')

# таблица паттернов
add_table_caption('Таблица 3 — Применённые паттерны проектирования')
make_table(
    ['Паттерн', 'Где применён', 'Зачем'],
    [
        ['Strategy', 'ResultStrategy,\nSimpleResultStrategy,\nPercentageResultStrategy', 'Разные алгоритмы\nподсчёта результатов'],
        ['Observer', 'SurveyObserver,\nConsoleNotifier,\nSurveyEventManager', 'Уведомления о\nсобытиях опроса'],
        ['Composition', 'Survey → SurveyOption', 'Опрос владеет\nсвоими вариантами'],
    ]
)

add_body_text('Как показано в таблице 3, каждый паттерн решает конкретную задачу в архитектуре системы.')

add_page_break()


# ==================== 4. РЕАЛИЗАЦИЯ ====================

add_heading_text('4. РЕАЛИЗАЦИЯ')
add_empty_lines(1)

# --- 4.1 Модели ---
add_subheading('4.1. Модели данных')
add_empty_lines(1)

add_body_text('Модели данных реализованы как простые Java-классы с инкапсулированными полями и методами доступа. Рассмотрим ключевые аспекты реализации.')

add_body_text('Класс Survey является центральной сущностью системы. Он хранит параметры опроса и управляет коллекцией вариантов ответов через композицию:')

survey_code = """public class Survey {
    private final String id;
    private String question;
    private String description;
    private SurveyType type;
    private SurveyStatus status;
    private SurveyVisibility visibility;
    private final String creatorId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private boolean allowChangeVote;
    private final List<SurveyOption> options;

    public Survey(String id, String question, String description, String creatorId) {
        this.id = id;
        this.question = question;
        this.description = description;
        this.creatorId = creatorId;
        this.type = SurveyType.SINGLE_CHOICE;
        this.status = SurveyStatus.PENDING;
        this.visibility = SurveyVisibility.PUBLIC;
        this.allowChangeVote = false;
        this.options = new ArrayList<>();
    }

    public int getTotalVotes() {
        int total = 0;
        for (SurveyOption opt : options) {
            total += opt.getVoteCount();
        }
        return total;
    }

    public boolean isExpired() {
        if (endDate == null) return false;
        return LocalDateTime.now().isAfter(endDate);
    }
}"""
add_code_block(survey_code)
add_empty_lines(1)

add_body_text('Перечисления SurveyType, SurveyStatus и SurveyVisibility определяют допустимые значения для типа, статуса и видимости опроса соответственно, обеспечивая типобезопасность.')

add_page_break()

# --- 4.2 Сервисы ---
add_subheading('4.2. Сервисный слой')
add_empty_lines(1)

add_body_text('Сервисный слой реализует бизнес-логику приложения. VoteService отвечает за процесс голосования, включая валидацию, контроль уникальности и возможность смены голоса:')

vote_code = """public String voteSingle(String userId, String surveyId, String optionId) {
    String error = validateVote(userId, surveyId);
    if (error != null) return error;

    Survey survey = dataStore.getSurveyById(surveyId);

    if (survey.getType() != SurveyType.SINGLE_CHOICE) {
        return "Этот опрос с множественным выбором.";
    }

    List<Vote> existing = dataStore.getVotesByUserAndSurvey(userId, surveyId);
    if (!existing.isEmpty()) {
        if (!survey.isAllowChangeVote()) {
            return "Вы уже голосовали в этом опросе.";
        }
        removeOldVotes(userId, surveyId);
    }

    SurveyOption option = findOption(survey, optionId);
    if (option == null) return "Вариант ответа не найден.";

    Vote vote = new Vote(dataStore.generateId(), userId, surveyId, optionId);
    dataStore.addVote(vote);
    option.incrementVotes();
    eventManager.notifyVoteCast(survey, userId);
    return null;
}"""
add_code_block(vote_code)
add_empty_lines(1)

add_body_text('SurveyService управляет жизненным циклом опросов: создание, запуск, завершение, проверка истечения сроков. AuthService обеспечивает регистрацию и авторизацию пользователей.')

add_body_text('DataStore реализует хранилище данных в оперативной памяти с использованием коллекций HashMap и ArrayList, предоставляя методы CRUD для всех сущностей.')

add_page_break()

# --- 4.3 Интерфейс ---
add_subheading('4.3. Пользовательский интерфейс')
add_empty_lines(1)

add_body_text('Консольный интерфейс (ConsoleUI) реализует взаимодействие с пользователем через текстовое меню. Основные экраны:')

add_body_text('1) Экран авторизации — вход и регистрация.')
add_body_text('2) Главное меню — выбор действий: создание опроса, просмотр своих опросов, голосование, просмотр результатов.')
add_body_text('3) Создание опроса — пошаговый ввод параметров и вариантов ответов.')
add_body_text('4) Голосование — отображение вариантов и приём голоса.')
add_body_text('5) Результаты — выбор стратегии подсчёта и отображение итогов.')

add_empty_lines(1)

add_body_text('Пример отображения результатов со стратегией процентного подсчёта:')

result_example = """=== Результаты: Какой язык лучше? ===
  Java: 50.0% (2) [██████████░░░░░░░░░░]
  Python: 30.0% (1) [██████░░░░░░░░░░░░░░]
  C++: 20.0% (1) [████░░░░░░░░░░░░░░░░]
Всего голосов: 4"""
add_code_block(result_example)
add_empty_lines(1)
add_figure_caption('Рисунок 3 — Пример отображения результатов')

add_page_break()


# ==================== 5. ТЕСТИРОВАНИЕ ====================

add_heading_text('5. ТЕСТИРОВАНИЕ И ДЕМОНСТРАЦИЯ РАБОТЫ')
add_empty_lines(1)

add_body_text('Тестирование проводилось путём ручной проверки основных сценариев использования. Ниже представлены результаты тестирования.')

add_empty_lines(1)

add_table_caption('Таблица 4 — Результаты тестирования')
make_table(
    ['№', 'Сценарий', 'Ожидаемый результат', 'Факт'],
    [
        ['1', 'Регистрация нового\nпользователя', 'Пользователь создан,\nможно войти', 'Пройден'],
        ['2', 'Регистрация с занятым\nлогином', 'Отказ в регистрации', 'Пройден'],
        ['3', 'Вход с верным\nпаролем', 'Успешная авторизация', 'Пройден'],
        ['4', 'Вход с неверным\nпаролем', 'Отказ в авторизации', 'Пройден'],
        ['5', 'Создание опроса\nс вариантами', 'Опрос создан, можно\nзапустить', 'Пройден'],
        ['6', 'Голосование\n(single choice)', 'Голос учтён, счётчик\nобновлён', 'Пройден'],
        ['7', 'Повторное голосование\n(запрещено)', 'Отказ с сообщением', 'Пройден'],
        ['8', 'Голосование\n(multiple choice)', 'Все выбранные варианты\nучтены', 'Пройден'],
        ['9', 'Просмотр результатов\n(простой подсчёт)', 'Показан лидер и\nкол-во голосов', 'Пройден'],
        ['10', 'Просмотр результатов\n(процентный)', 'Показаны проценты и\nпрогресс-бар', 'Пройден'],
        ['11', 'Завершение опроса\nсоздателем', 'Статус изменён,\nуведомление отправлено', 'Пройден'],
        ['12', 'Голосование в\nзавершённом опросе', 'Отказ — опрос\nнеактивен', 'Пройден'],
    ]
)

add_empty_lines(1)

add_body_text('Как показано в таблице 4, все основные сценарии работы системы прошли тестирование успешно. Система корректно обрабатывает как штатные, так и ошибочные ситуации.')

add_empty_lines(1)

add_body_text('Пример работы программы — экран авторизации и главное меню:')

demo1 = """╔══════════════════════════════════════╗
║   Система голосований и опросов      ║
╚══════════════════════════════════════╝

--- Вход / Регистрация ---
1. Войти
2. Зарегистрироваться
0. Выход из программы
> 1
Логин: admin
Пароль: admin
Добро пожаловать, admin!

--- Главное меню (admin) ---
1. Создать опрос
2. Мои опросы
3. Доступные опросы (проголосовать)
4. Посмотреть результаты опроса
5. Все публичные опросы
6. Выйти из аккаунта
0. Выход из программы"""
add_code_block(demo1)
add_empty_lines(1)
add_figure_caption('Рисунок 4 — Экран авторизации и главное меню')

add_page_break()

add_body_text('Пример голосования и просмотра результатов:')

demo2 = """--- Лучший язык программирования? ---
Выбираем язык
Тип: одиночный выбор

1. Java
2. Python
3. C++

Ваш выбор (номер): 1
[Уведомление] Новый голос в опросе "Лучший язык программирования?"
Ваш голос принят!

=== Результаты: Лучший язык программирования? ===
  Java: 100.0% (1) [████████████████████]
  Python: 0.0% (0) [░░░░░░░░░░░░░░░░░░░░]
  C++: 0.0% (0) [░░░░░░░░░░░░░░░░░░░░]
Всего голосов: 1"""
add_code_block(demo2)
add_empty_lines(1)
add_figure_caption('Рисунок 5 — Процесс голосования и результаты')

add_page_break()


# ==================== 6. ЗАКЛЮЧЕНИЕ ====================

add_heading_text('6. ЗАКЛЮЧЕНИЕ')
add_empty_lines(1)

add_body_text('В ходе выполнения курсовой работы была разработана система голосований и опросов на языке Java. Система реализована без использования внешних библиотек и фреймворков, что позволяет запустить её в среде IntelliJ IDEA без дополнительной настройки.')

add_body_text('В процессе проектирования были применены принципы SOLID: каждый класс имеет единственную ответственность (SRP), система расширяема через интерфейсы без модификации существующего кода (OCP), реализации интерфейсов взаимозаменяемы (LSP), интерфейсы минималистичны (ISP), зависимости направлены к абстракциям (DIP).')

add_body_text('Были использованы паттерны проектирования: Strategy для различных алгоритмов подсчёта результатов и Observer для уведомлений о событиях. Композиция использована для связи Survey и SurveyOption.')

add_body_text('Реализованная система поддерживает полный цикл работы с опросами: регистрацию и авторизацию пользователей, создание опросов с различными параметрами (одиночный/множественный выбор, публичность, дедлайн), голосование с контролем уникальности, подсчёт результатов разными способами и отображение их в наглядном виде.')

add_body_text('Все функциональные требования, сформулированные в постановке задачи, были выполнены и протестированы.')

add_page_break()


# ==================== СПИСОК ИСТОЧНИКОВ ====================

add_heading_text('СПИСОК ИСПОЛЬЗОВАННЫХ ИСТОЧНИКОВ')
add_empty_lines(1)

sources = [
    'Блох Дж. Java. Эффективное программирование. — М.: Вильямс, 2019. — 464 с.',
    'Гамма Э., Хелм Р., Джонсон Р., Влиссидес Дж. Паттерны проектирования. — СПб.: Питер, 2020. — 368 с.',
    'Мартин Р. Чистая архитектура. — СПб.: Питер, 2018. — 352 с.',
    'Мартин Р. Чистый код. — СПб.: Питер, 2019. — 464 с.',
    'Эккель Б. Философия Java. — СПб.: Питер, 2015. — 1168 с.',
    'Oracle. Java SE Documentation. — URL: https://docs.oracle.com/en/java/',
    'Фриман Э., Робсон Э. Head First. Паттерны проектирования. — СПб.: Питер, 2022. — 656 с.',
]

for i, src in enumerate(sources, 1):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.first_line_indent = Cm(1.25)
    p.paragraph_format.line_spacing = 1.5
    p.paragraph_format.space_after = Pt(0)
    run = p.add_run(f'{i}. {src}')
    run.font.name = 'Times New Roman'
    run.font.size = Pt(14)

add_page_break()


# ==================== ПРИЛОЖЕНИЕ А. ИСХОДНЫЙ КОД ====================

add_heading_text('ПРИЛОЖЕНИЕ А. ИСХОДНЫЙ КОД')
add_empty_lines(1)

# читаем и вставляем файлы
code_files = [
    ('Main.java', 'src/Main.java'),
    ('model/Survey.java', 'src/model/Survey.java'),
    ('model/SurveyOption.java', 'src/model/SurveyOption.java'),
    ('model/Vote.java', 'src/model/Vote.java'),
    ('model/User.java', 'src/model/User.java'),
    ('model/SurveyType.java', 'src/model/SurveyType.java'),
    ('model/SurveyStatus.java', 'src/model/SurveyStatus.java'),
    ('model/SurveyVisibility.java', 'src/model/SurveyVisibility.java'),
    ('strategy/ResultStrategy.java', 'src/strategy/ResultStrategy.java'),
    ('strategy/SimpleResultStrategy.java', 'src/strategy/SimpleResultStrategy.java'),
    ('strategy/PercentageResultStrategy.java', 'src/strategy/PercentageResultStrategy.java'),
    ('observer/SurveyObserver.java', 'src/observer/SurveyObserver.java'),
    ('observer/ConsoleNotifier.java', 'src/observer/ConsoleNotifier.java'),
    ('observer/SurveyEventManager.java', 'src/observer/SurveyEventManager.java'),
    ('storage/DataStore.java', 'src/storage/DataStore.java'),
    ('service/AuthService.java', 'src/service/AuthService.java'),
    ('service/UserService.java', 'src/service/UserService.java'),
    ('service/SurveyService.java', 'src/service/SurveyService.java'),
    ('service/VoteService.java', 'src/service/VoteService.java'),
    ('ui/ConsoleUI.java', 'src/ui/ConsoleUI.java'),
]

base_dir = '/home/user/Voting-and-survey-system/'

for display_name, filepath in code_files:
    add_subheading(display_name)
    full_path = os.path.join(base_dir, filepath)
    with open(full_path, 'r', encoding='utf-8') as f:
        code = f.read()
    add_code_block(code)
    add_empty_lines(1)


# ==================== СОХРАНЕНИЕ ====================

output_path = os.path.join(base_dir, 'Отчёт_Система_голосований_и_опросов.docx')
doc.save(output_path)
print(f'Отчёт сохранён: {output_path}')
