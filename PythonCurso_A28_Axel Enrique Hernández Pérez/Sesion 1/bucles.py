"""Sesión 1: bucles for y while.

Autor: Axel Hernandez
"""

import sys


def demostrar_for() -> None:
    """Muestra ejemplos de repetición definida con for."""
    # Ejemplo sin for
    print("     *    ")
    print("    ***   ")
    print("   *****  ")
    print("  *******  ")
    print(" ********* ")
    print("    |||    ")
    print("    |||    ")

    # Ejemplo con for (árbol)
    for i in range(1, 6):
        espacios = 5 - i
        estrellas = 2 * i - 1
        print(" " * espacios + "*" * estrellas)

    for _ in range(2):
        print("   |||")

    # Recorrido de listas sin y con for
    frutas = ["manzana", "plátano", "uva"]
    print(f"Me gusta la {frutas[0]}")
    print(f"Me gusta la {frutas[1]}")
    print(f"Me gusta la {frutas[2]}")

    for fruta in frutas:
        print(f"Me gusta la {fruta}")


def demostrar_while() -> None:
    """Muestra ejemplos de repetición condicional con while."""
    contador = 1
    while contador <= 3:
        print("Vuelta número:", contador)
        contador += 1

    contrasena_correcta = "hola1234"
    contrasena = ""
    if not sys.stdin.isatty():
        print("Validación interactiva de contraseña omitida (modo no interactivo).")
        return

    try:
        while contrasena != contrasena_correcta:
            if contrasena != "":
                print("¡Contraseña incorrecta! Intenta de nuevo.")
            contrasena = input("Ingresa la contraseña: ")
        print("¡Contraseña correcta! Bienvenido, Axel Hernandez.")
    except EOFError:
        print("Validación interactiva de contraseña omitida (sin stdin).")


if __name__ == "__main__":
    demostrar_for()
    demostrar_while()
