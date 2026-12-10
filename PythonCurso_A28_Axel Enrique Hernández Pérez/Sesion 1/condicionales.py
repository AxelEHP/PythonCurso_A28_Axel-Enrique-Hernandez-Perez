"""Sesión 1: estructuras condicionales if, elif, else, and, or e in.

Autor: Axel Hernandez
"""


def main() -> None:
    """Ejecuta ejemplos de condicionales y operadores lógicos."""
    a = 1
    b = 2
    if a > b:
        print("Sí")
    else:
        print("No")

    # if, elif y else
    nota = 90
    if nota >= 90:
        print("Excelente")
    elif nota > 70:
        print("Aprobado")
    elif nota > 50:
        print("Regular")
    else:
        print("Reprobado")

    # Operadores lógicos or y and
    es_fin_de_semana = False
    es_festivo = True
    if es_fin_de_semana or es_festivo:
        print("Hoy no se trabaja")

    edad = 25
    tiene_licencia = False
    if edad >= 18 and tiene_licencia:
        print("Puedes conducir")
    else:
        print("No puedes conducir")

    # Búsqueda de subcadenas con in
    text = "mundo"
    if "Hola" in text or "Adiós" in text:
        print("Se encontró la palabra 'Hola' o 'Adiós' en el texto.")
    else:
        print("No se encontró la palabra 'Hola' o 'Adiós' en el texto.")


if __name__ == "__main__":
    main()
