import * as React from 'react';
import { Box, Button, Paper, Tab, Tabs } from '@mui/material';
import { useParams } from 'react-router-dom';
import { PictureAsPdf } from '@mui/icons-material';

import { TabPanel } from '@/components/tab-panel';
import { PageContentHeader } from '@/components/page-content-header';
import { StudentProfile } from '@/components/user-account-profile';
import { useLazyDownloadStudentReportQuery } from '../api/student-api';

const tabs = ['Profile'];
export const ViewStudent = () => {
  const { id } = useParams();
  const [tab, setTab] = React.useState(0);
  const [downloadReport, { isFetching }] = useLazyDownloadStudentReportQuery();

  React.useEffect(() => {
    setTab(0);
  }, []);

  const handleTabChange = (_event: React.SyntheticEvent, index: number) => {
    setTab(index);
  };

  const handleDownload = async () => {
    if (!id) return;
    try {
      const blob = await downloadReport(id).unwrap();
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `student-${id}-report.pdf`;
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);
    } catch (error) {
      console.error(error);
    }
  };

  return (
    <>
      <Box sx={{ display: 'flex', alignItems: 'center' }}>
        <PageContentHeader heading='Account Details' />
        <Box sx={{ ml: 'auto' }}>
          <Button
            size='small'
            variant='contained'
            color='primary'
            startIcon={<PictureAsPdf />}
            disabled={!id || isFetching}
            onClick={handleDownload}
          >
            Download PDF
          </Button>
        </Box>
      </Box>
      <Box component={Paper} sx={{ p: 1 }}>
        <Tabs
          variant='scrollable'
          value={tab}
          onChange={handleTabChange}
          sx={{ borderRight: 1, borderColor: 'divider' }}
        >
          {tabs.map((tab) => (
            <Tab key={tab} label={tab} />
          ))}
        </Tabs>
        <Box sx={{ display: 'flex', flexGrow: 1 }}>
          <TabPanel value={tab} index={0}>
            <StudentProfile id={id} />
          </TabPanel>
        </Box>
      </Box>
    </>
  );
};
