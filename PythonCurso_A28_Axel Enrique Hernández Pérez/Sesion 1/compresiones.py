"""Sesión 1: listas por comprensión (list comprehensions).

Autor: Axel Hernandez
"""


def main() -> None:
    """Compara la construcción tradicional de listas con comprensiones."""
    # Formato tradicional
    cuadrados_tradicional = []
    for x in range(5):
        cuadrados_tradicional.append(x * x)
    print(cuadrados_tradicional)

    # Con comprensión de lista
    cuadrados = [x * x for x in range(5)]
    print(cuadrados)

    # Agregando condición de filtrado
    pares = [n for n in range(1, 10) if n % 2 == 0]
    print(pares)


if __name__ == "__main__":
    main()
