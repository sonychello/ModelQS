
import sys
import re
import zipfile
from pathlib import Path

import pandas as pd
import matplotlib.pyplot as plt
from reportlab.lib.pagesizes import A4, landscape
from reportlab.lib.utils import ImageReader
from reportlab.pdfgen import canvas


SERIES = [
    "Источники",
    "Приборы",
    "Буфер",
    "Интервал генерации",
    "Время обслуживания",
]

METRICS = {
    "Вероятность отказа": "Вероятность отказа",
    "Время пребывания": "Время пребывания",
    "Загрузка приборов": "Загрузка",
}


def number(value):
    value = str(value).strip().replace(" ", "").replace("\u00a0", "")
    if not value:
        return float("nan")

    if "," in value and "." not in value:
        value = value.replace(",", ".")

    return float(value)


def safe_name(text):
    replacements = {
        "а": "a", "б": "b", "в": "v", "г": "g",
        "д": "d", "е": "e", "ё": "e", "ж": "zh",
        "з": "z", "и": "i", "й": "y", "к": "k",
        "л": "l", "м": "m", "н": "n", "о": "o",
        "п": "p", "р": "r", "с": "s", "т": "t",
        "у": "u", "ф": "f", "х": "kh", "ц": "ts",
        "ч": "ch", "ш": "sh", "щ": "sch", "ы": "y",
        "э": "e", "ю": "yu", "я": "ya",
    }

    text = "".join(replacements.get(c, c) for c in text.lower())
    return re.sub(r"[^a-z0-9_-]+", "_", text).strip("_")


def load_csv(filename):
    df = pd.read_csv(
        filename,
        sep=";",
        dtype=str,
        encoding="utf-8-sig"
    )

    df.columns = df.columns.str.strip()

    required = [
        "Серия",
        "Значение",
        "Вероятность отказа",
        "Время пребывания",
        "Загрузка",
    ]

    missing = [col for col in required if col not in df.columns]

    if missing:
        raise ValueError(
            "Отсутствуют столбцы: " + ", ".join(missing)
        )

    for col in required[1:]:
        df[col] = df[col].map(number)

    df["Серия"] = df["Серия"].str.strip()

    return df


def build_graphs(df):
    output_dir = Path("graphs_png")
    output_dir.mkdir(exist_ok=True)

    images = []

    for series in SERIES:
        data = df[df["Серия"] == series].copy()

        if data.empty:
            print(f"Серия не найдена: {series}")
            continue

        # Сортируем точки по значению изменяемого параметра.
        data = data.sort_values("Значение")

        for title, column in METRICS.items():
            points = data.dropna(subset=[column])

            x = points["Значение"].tolist()
            y = points[column].tolist()

            # Вероятность отказа и загрузка переводятся в проценты.
            if title in ("Вероятность отказа", "Загрузка приборов"):
                y = [value * 100 for value in y]
                ylabel = title + ", %"
            else:
                ylabel = title

            fig, ax = plt.subplots(figsize=(11.7, 8.3))

            ax.plot(x, y, marker="o", linewidth=1.5)

            ax.set_title(
                f"Зависимость характеристики «{title.lower()}» "
                f"от параметра «{series.lower()}»",
                fontsize=14
            )

            ax.set_xlabel(series, fontsize=12)
            ax.set_ylabel(ylabel, fontsize=12)

            ax.grid(True, alpha=0.35)

            fig.tight_layout()

            filename = (
                f"{safe_name(series)}__{safe_name(title)}.png"
            )

            path = output_dir / filename

            fig.savefig(path, dpi=220, bbox_inches="tight")
            plt.close(fig)

            images.append(path)

    return images


def build_pdf(images):
    pdf_path = Path("Графики_исследования_СМО.pdf")

    page_width, page_height = landscape(A4)
    pdf = canvas.Canvas(
        str(pdf_path),
        pagesize=(page_width, page_height)
    )

    margin = 24

    for path in images:
        image = ImageReader(str(path))
        width, height = image.getSize()

        max_width = page_width - 2 * margin
        max_height = page_height - 2 * margin

        scale = min(
            max_width / width,
            max_height / height
        )

        draw_width = width * scale
        draw_height = height * scale

        x = (page_width - draw_width) / 2
        y = (page_height - draw_height) / 2

        pdf.drawImage(
            image,
            x,
            y,
            width=draw_width,
            height=draw_height,
            preserveAspectRatio=True,
            mask="auto"
        )

        pdf.showPage()

    pdf.save()

    return pdf_path


def build_zip(images):
    zip_path = Path("Графики_СМО_PNG.zip")

    with zipfile.ZipFile(
        zip_path,
        "w",
        compression=zipfile.ZIP_DEFLATED
    ) as archive:

        for path in images:
            archive.write(path, arcname=path.name)

    return zip_path


def main():
    if len(sys.argv) < 2:
        print("Использование:")
        print("python build_smo_graphs.py graph-samples.csv")
        return

    csv_path = Path(sys.argv[1])

    if not csv_path.exists():
        raise FileNotFoundError(csv_path)

    df = load_csv(csv_path)

    images = build_graphs(df)

    if not images:
        raise RuntimeError("Графики не были построены.")

    pdf_path = build_pdf(images)
    zip_path = build_zip(images)

    print(f"Построено графиков: {len(images)}")
    print(f"PDF: {pdf_path.resolve()}")
    print(f"ZIP: {zip_path.resolve()}")
    print(f"PNG: {Path('graphs_png').resolve()}")


if __name__ == "__main__":
    main()
