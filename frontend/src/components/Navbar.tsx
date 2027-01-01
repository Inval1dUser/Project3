import AppBar from '@mui/material/AppBar';
import Toolbar from '@mui/material/Toolbar';


export default function Navbar() {

  return (
    <>
      <AppBar position="static">
        <Toolbar
          disableGutters
          variant="dense"
          sx={{
            flexWrap: { xs: "wrap", sm: "nowrap" },
            gap: 1,
            marginLeft: "1vw",
            marginRight: "1vw",
            py: { xs: 1, sm: 0 },
          }}
        >
        </Toolbar>
      </AppBar>
    </>
  );
}
