"""Sesión 1: operador ternario frente a if-else tradicional.

Autor: Axel Hernandez
"""


def main() -> None:
    """Compara la forma tradicional de if-else con el operador ternario."""
    # Formato tradicional
    edad = 20
    if edad >= 18:
        mensaje = "Mayor de edad"
    else:
        mensaje = "Menor de edad"
    print(mensaje)

    # Con operador ternario
    edad = 17
    mensaje = "Mayor de edad" if edad >= 18 else "Menor de edad"
    print(mensaje)


if __name__ == "__main__":
    main()
