"""Pruebas unitarias para el modelo Cliente (Sesión 4).

Autor: Axel Hernandez
"""

from pathlib import Path
import sys

import pytest

if __name__ == "__main__":
    sys.path.insert(0, str(Path(__file__).resolve().parents[3]))

from Sesion4.complementarios.models.cliente import Cliente  # noqa: E402


@pytest.mark.parametrize(
    "nombre, correo",
    [
        ("Axel Hernandez", "axel.hernandez@mail.com"),
        ("Ana", "ana@mail.com"),
    ],
)
def test_validar_email_valido(nombre: str, correo: str) -> None:
    """Verifica que correos válidos devuelvan True."""
    cliente = Cliente(nombre, correo)
    assert cliente.validar_email() is True


@pytest.mark.parametrize(
    "correo",
    [
        "sin_arroba.com",
        "maria@localhost",
        "@mail.com",
        "axel@",
        "axel@mail.",
        "axel@mail..com",
        "axel hernandez@mail.com",
        "a@b@mail.com",
        "",
    ],
)
def test_validar_email_invalido(correo: str) -> None:
    """Verifica que correos mal formados devuelvan False."""
    cliente = Cliente("Axel Hernandez", correo)
    assert cliente.validar_email() is False


def test_saludar_y_str() -> None:
    """Verifica la representación legible y saludo del cliente."""
    cliente = Cliente("  Axel Hernandez  ", "axel@mail.com")
    assert cliente.saludar() == "Bienvenido, Axel Hernandez (axel@mail.com)"
    assert str(cliente) == "Cliente(Axel Hernandez <axel@mail.com>, correo válido)"


if __name__ == "__main__":
    raise SystemExit(pytest.main([__file__, "-v"]))
