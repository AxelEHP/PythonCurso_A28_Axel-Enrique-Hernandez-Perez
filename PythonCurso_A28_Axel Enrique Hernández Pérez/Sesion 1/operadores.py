"""Sesión 1: operadores de comparación e identidad.

Autor: Axel Hernandez
"""


def main() -> None:
    """Demuestra operadores de comparación y el operador 'is'."""
    # Operadores de comparación
    print(5 == 6)
    print(5 != 6)
    print(5 > 6)
    print(5 < 6)
    print(5 >= 6)
    print(5 <= 6)

    # Operadores de identidad
    x = 5
    y = 5
    print(x is y)

    y = 8
    print(x is y)
    print(x is not None)

    producto = "Laptop"
    print(producto is None)

    # Caché de enteros pequeños en CPython (-5 a 256)
    a = 256
    b = 256
    print(a is b)
    print(a == b)

    c = 257
    d = 257
    print(c is d)
    print(c == d)


if __name__ == "__main__":
    main()
