"""Sphinx configuration of the user manual. Use build.py to build it."""

project = "Boulder Dash"
html_title = "Boulder Dash"

extensions = ["myst_parser"]
# for the pictures of the elements, e.g. []{.sprite .boulder}
myst_enable_extensions = ["attrs_inline"]

html_theme = "alabaster"
html_theme_options = {
    # the manual is shown in a small window
    "nosidebar": True,
    "page_width": "auto",
    "body_max_width": "auto",
    "show_relbar_bottom": True,
    "show_powered_by": False,
}
html_show_copyright = False
html_copy_source = False
html_use_index = False
html_permalinks = False

# the pictures are those of the game, custom.css cuts them out
SPRITES = "../../src/main/resources/drawable/field/"
ELEMENTS = ["rockford", "dirt", "diamond", "door", "boulder", "brickwall", "magicwall", "expandingwall", "steelwall"]
html_static_path = ["_static"] + [f"{SPRITES}{name}.gif" for name in ELEMENTS]
