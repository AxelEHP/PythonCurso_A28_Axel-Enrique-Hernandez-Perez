"""Sesión 1: variables, tipos de datos básicos y type hints.

Autor: Axel Hernandez
"""

import sys


def demostrar_tipos_basicos() -> None:
    """Muestra ejemplos de str, int, float, complex y bool."""
    # String
    text = "Hola mundo"
    print(text)
    text += " desde Python"
    print(text)
    text = "A" * 5
    print(text)
    text_tipado: str = "Hola mundo"
    print("Tipado str:", text_tipado)

    # Int
    number = 10
    print(number)
    number += 5
    print(number)
    number_tipado: int = 10
    print("Tipado int:", number_tipado)

    # Float
    decimal = 10.5
    print(decimal)
    decimal += 0.2
    print(decimal)
    decimal_tipado: float = 10.5
    print("Tipado float:", decimal_tipado)

    # Complex
    complejo: complex = 3 + 4j
    print(complejo)
    print(complejo.real)
    print(complejo.imag)

    # Boolean
    is_active = True
    print(is_active)
    is_active = False
    print(is_active)
    is_active = 1 == 1
    print(is_active)
    is_active = 1 > 3
    print(is_active)
    is_active_tipado: bool = True
    print("Tipado bool:", is_active_tipado)


def demostrar_colecciones_y_none() -> None:
    """Muestra ejemplos de list, tuple, dict, set, None y type hints."""
    # List
    list_of_numbers: list[int] = [1, 2, 3, 4, 5]
    print(list_of_numbers)
    list_of_numbers.append(6)
    print(list_of_numbers)

    list_of_any: list[int | str | bool | None] = [1, "a", True, None]
    print(list_of_any)
    print(list_of_any[1])

    # Tuple (inmutable: tuple_of_numbers[0] = 4 produciría TypeError)
    tuple_of_numbers: tuple[int, ...] = (1, 2, 3)
    print(tuple_of_numbers)
    print(tuple_of_numbers[1])

    # Dict
    dict_of_products: dict[str, str | int | bool] = {
        "nombre": "Teclado",
        "precio": 500,
        "disponible": True,
    }
    print(dict_of_products)
    dict_of_products["nombre"] = "Mouse"
    print(dict_of_products)
    dict_of_products["marca"] = "Logitech"
    print(dict_of_products)
    del dict_of_products["marca"]
    print(dict_of_products)

    # Set
    set_of_products: set[str] = {"Teclado", "Mouse", "Monitor"}
    print(set_of_products)
    set_con_duplicados = {"Monitor", "Teclado", "Mouse", "Monitor", "Mouse"}
    print(set_con_duplicados)
    set_of_products.add("Pantalla")
    set_of_products.remove("Mouse")
    print(set_of_products)

    # None
    vacio = None
    print(vacio)
    print(type(vacio))

    # Type hints informativos (no restringen tipos en tiempo de ejecución)
    lista: list[int] = []
    lista.append(1)
    lista.append(2)
    lista.append(3)
    lista.append("a")  # type: ignore[arg-type]
    print(lista)

    valor: int | str = 50
    print(valor, type(valor))
    valor = "Hola"
    print(valor, type(valor))


def solicitar_numero_opcional() -> None:
    """Lee un número desde entrada estándar si está disponible."""
    if not sys.stdin.isatty():
        print("Entrada interactiva omitida (modo no interactivo).")
        return

    try:
        entrada = input("Ingrese un número: ")
        var = int(entrada)
        print("Número ingresado:", var)
    except (EOFError, ValueError):
        print("Entrada interactiva omitida o no numérica.")


if __name__ == "__main__":
    demostrar_tipos_basicos()
    demostrar_colecciones_y_none()
    solicitar_numero_opcional()
