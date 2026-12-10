"""Sesión 1: uso avanzado de break, continue y else en bucles.

Autor: Axel Hernandez
"""


def main() -> None:
    """Demuestra el comportamiento de break, continue y else."""
    # Bucle con break (sin else)
    for n in range(5):
        if n == 3:
            print("se obtiene el valor 3")
            break
        print(n)

    # Bucle con break (con else: el else no se ejecuta si hay break)
    for n in range(5):
        if n == 3:
            print("se obtiene el valor 3")
            break
    else:
        print("El bucle se detuvo con break, no se ejecuta el else")

    # Bucle sin break (el else se ejecuta al finalizar normalmente)
    for n in range(5):
        if n == 3:
            print("se obtiene el valor 3")
    else:
        print("El bucle terminó normalmente, se ejecuta el else")

    # Bucle con continue
    for n in range(5):
        if n == 2:
            print("se obtiene el valor 2")
            continue
        print(n)


if __name__ == "__main__":
    main()
