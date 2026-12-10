"""Pruebas unitarias para los módulos de poke_api.

Autor: Axel Hernandez
"""

import importlib.util
from pathlib import Path
import sys
from unittest.mock import MagicMock, patch

import pytest
import requests

POKE_API_DIR = Path(__file__).resolve().parents[1]
if str(POKE_API_DIR) not in sys.path:
    sys.path.insert(0, str(POKE_API_DIR))

from paquete_1 import (  # noqa: E402
    extraer_resumen_pokemon,
    obtener_datos,
    obtener_pokemon,
)
from paquete_2 import (  # noqa: E402
    imprimir_color,
    mostrar_pokemon,
    mostrar_recursos_api,
)


def _cargar_main():
    """Carga poke_api/main.py sin colisionar con otros main.py."""
    spec = importlib.util.spec_from_file_location(
        "poke_api_main",
        POKE_API_DIR / "main.py",
    )
    modulo = importlib.util.module_from_spec(spec)
    assert spec.loader is not None
    spec.loader.exec_module(modulo)
    return modulo


def test_obtener_datos_exitoso():
    """Verifica que obtener_datos retorne el JSON decodificado."""
    respuesta_mock = MagicMock()
    respuesta_mock.json.return_value = {"pokemon": "https://pokeapi.co/v2/"}

    with patch(
        "paquete_1.modulo_1.requests.get",
        return_value=respuesta_mock,
    ) as mock_get:
        resultado = obtener_datos("https://pokeapi.co/api/v2/")

    mock_get.assert_called_once_with("https://pokeapi.co/api/v2/", timeout=10)
    respuesta_mock.raise_for_status.assert_called_once()
    assert resultado == {"pokemon": "https://pokeapi.co/v2/"}


def test_obtener_datos_url_vacia():
    """Verifica que una URL vacía lance ValueError."""
    with pytest.raises(ValueError):
        obtener_datos("   ")


def test_obtener_pokemon_normaliza_nombre():
    """Verifica que obtener_pokemon normalice el nombre a minúsculas."""
    with patch(
        "paquete_1.modulo_2.obtener_datos",
        return_value={"name": "pikachu"},
    ) as mock_datos:
        resultado = obtener_pokemon("  Pikachu  ")

    mock_datos.assert_called_once_with(
        "https://pokeapi.co/api/v2/pokemon/pikachu",
        timeout=10,
    )
    assert resultado["name"] == "pikachu"


def test_extraer_resumen_pokemon():
    """Verifica la extracción de campos clave de un Pokémon."""
    crudo = {
        "id": 25,
        "name": "pikachu",
        "height": 4,
        "weight": 60,
        "types": [{"type": {"name": "electric"}}],
        "abilities": [
            {"ability": {"name": "static"}},
            {"ability": {"name": "lightning-rod"}},
        ],
    }

    resumen = extraer_resumen_pokemon(crudo)

    assert resumen == {
        "id": 25,
        "nombre": "pikachu",
        "altura": 4,
        "peso": 60,
        "tipos": ["electric"],
        "habilidades": ["static", "lightning-rod"],
    }


def test_imprimir_color_y_mostrar_pokemon(capsys):
    """Verifica que imprimir_color y mostrar_pokemon escriban en salida."""
    imprimir_color("Hola PokeAPI", "cyan")
    mostrar_pokemon(
        {
            "id": 25,
            "nombre": "pikachu",
            "altura": 4,
            "peso": 60,
            "tipos": ["electric"],
            "habilidades": ["static"],
        }
    )

    salida = capsys.readouterr().out
    assert "Hola PokeAPI" in salida
    assert "Pikachu" in salida
    assert "electric" in salida


def test_main_maneja_error_de_red(capsys):
    """Verifica que main retorne código 1 si falla la conexión."""
    poke_main = _cargar_main()
    with patch(
        "paquete_1.modulo_1.requests.get",
        side_effect=requests.RequestException("Sin conexión"),
    ):
        codigo = poke_main.main("pikachu")

    salida = capsys.readouterr().out
    assert codigo == 1
    assert "Entrenador: Axel Hernandez" in salida
    assert "No se pudo conectar con PokeAPI" in salida


def test_obtener_pokemon_nombre_vacio():
    """Verifica que un nombre vacío lance ValueError."""
    with pytest.raises(ValueError, match="no puede estar vacío"):
        obtener_pokemon("   ")


def test_mostrar_recursos_api_limita_elementos(capsys):
    """Verifica que mostrar_recursos_api respete el límite indicado."""
    recursos = {f"recurso_{i}": f"https://api/{i}" for i in range(6)}
    mostrar_recursos_api(recursos, limite=2)

    salida = capsys.readouterr().out
    assert "recurso_0" in salida
    assert "recurso_1" in salida
    assert "recurso_2" not in salida


def test_main_exitoso(capsys):
    """Verifica el flujo completo de poke_api.main cuando la API responde."""
    poke_main = _cargar_main()
    respuesta_raiz = MagicMock()
    respuesta_raiz.json.return_value = {"pokemon": "https://pokeapi.co/api/v2/pokemon/"}
    respuesta_pokemon = MagicMock()
    respuesta_pokemon.json.return_value = {
        "id": 25,
        "name": "pikachu",
        "height": 4,
        "weight": 60,
        "types": [{"type": {"name": "electric"}}],
        "abilities": [{"ability": {"name": "static"}}],
    }

    with patch(
        "paquete_1.modulo_1.requests.get",
        side_effect=[respuesta_raiz, respuesta_pokemon],
    ):
        codigo = poke_main.main("pikachu")

    salida = capsys.readouterr().out
    assert codigo == 0
    assert "Entrenador: Axel Hernandez" in salida
    assert "Pikachu" in salida
    assert "electric" in salida
