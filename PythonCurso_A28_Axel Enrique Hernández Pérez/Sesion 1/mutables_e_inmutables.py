"""Sesión 1: diferencia entre tipos inmutables y mutables con id().

Autor: Axel Hernandez
"""


def demostrar_inmutables() -> None:
    """Muestra que modificar un tipo inmutable crea un objeto nuevo."""
    number = 1000
    print(f"INT antes: {number} -", id(number))
    number += 1
    print(f"INT después: {number} -", id(number))

    text = "Hola"
    print(f"\nSTR antes: {text} -", id(text))
    text += " mundo"
    print(f"STR después: {text} -", id(text))

    active = True
    print(f"\nBOOL antes: {active} -", id(active))
    active = False
    print(f"BOOL después: {active} -", id(active))

    items = (1, 2, 3)
    print(f"\nTUPLE antes: {items} -", id(items))
    items += (4,)
    print(f"TUPLE después: {items} -", id(items))


def demostrar_mutables() -> None:
    """Muestra que un tipo mutable conserva su identidad al modificarse."""
    numbers = [1, 2, 3]
    print(f"\nLIST antes: {numbers} -", id(numbers))
    numbers.append(4)
    print(f"LIST después: {numbers} -", id(numbers))

    set_items = {1, 2, 3}
    print(f"\nSET antes: {set_items} -", id(set_items))
    set_items.add(4)
    print(f"SET después: {set_items} -", id(set_items))

    dict_items = {"a": 1, "b": 2, "c": 3}
    print(f"\nDICT antes: {dict_items} -", id(dict_items))
    dict_items["d"] = 4
    print(f"DICT después: {dict_items} -", id(dict_items))


if __name__ == "__main__":
    demostrar_inmutables()
    demostrar_mutables()
